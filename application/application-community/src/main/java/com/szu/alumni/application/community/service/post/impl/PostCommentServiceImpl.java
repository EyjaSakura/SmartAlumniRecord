package com.szu.alumni.application.community.service.post.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.community.service.post.PostCommentService;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.post.request.CommentPublishRequest;
import com.szu.alumni.component.common.dto.post.response.CommentReplyResponse;
import com.szu.alumni.component.common.dto.post.response.CommentResponse;
import com.szu.alumni.component.common.entity.post.PostCommentEntity;
import com.szu.alumni.component.common.entity.post.PostCommentLikeEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.repository.dao.post.PostCommentDao;
import com.szu.alumni.component.repository.dao.post.PostCommentLikeDao;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 帖子评论服务实现类
 * 提供评论的增删改查、点赞等功能
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostCommentServiceImpl implements PostCommentService {

    private final PostDao postDao;
    private final UserDao userDao;
    private final PostCommentDao postCommentDao;
    private final PostCommentLikeDao postCommentLikeDao;
    private final RBloomFilter<Long> postDetailCachePenetrationBloomFilter;

    /**
     * 评论撤销时间限制（分钟）
     */
    private static final long COMMENT_DELETE_TIMEOUT_MINUTES = 2;

    /**
     * 每条顶级评论默认显示的回复数量
     */
    private static final int DEFAULT_REPLY_COUNT = 3;

    @Override
    public PageResult<CommentResponse> getCommentList(Long postId, Integer pageNum, Integer pageSize) {
        // 验证帖子是否存在
        AssertUtil.isTrue(postDetailCachePenetrationBloomFilter.contains(postId), ResultCode.POST_NOT_FOUND);
        
        // 获取当前用户ID
        Long currentUserId = UserContextHolder.getUserId();
        AssertUtil.notNull(currentUserId, ResultCode.NO_LOGIN);
        
        // 分页查询顶级评论
        Page<PostCommentEntity> page = postCommentDao.pageByPostId(postId, pageNum, pageSize);
        List<PostCommentEntity> comments = page.getRecords();
        
        if (CollUtil.isEmpty(comments)) {
            return new PageResult<>(Collections.emptyList(), 0L, (long) pageNum, (long) pageSize);
        }
        
        // 收集所有顶级评论的ID
        List<Long> parentIds = comments.stream()
                .map(PostCommentEntity::getId)
                .collect(Collectors.toList());
        
        // 批量查询子评论（所有父评论的子评论一次性查出来）
        List<PostCommentEntity> allReplies = postCommentDao.listByParentIds(parentIds);
        
        // 按父评论ID分组，每组只取前3条
        Map<Long, List<PostCommentEntity>> repliesMap = allReplies.stream()
                .collect(Collectors.groupingBy(PostCommentEntity::getParentId));
        
        // 批量统计子评论数量
        Map<Long, Long> replyCountMap = postCommentDao.countByParentIds(parentIds);
        
        // 收集所有需要查询的用户ID（包括评论者和被回复者）
        Set<Long> userIds = comments.stream()
                .map(PostCommentEntity::getUserId)
                .collect(Collectors.toSet());
        
        allReplies.forEach(reply -> {
            userIds.add(reply.getUserId());
            if (reply.getReplyToUserId() != null) {
                userIds.add(reply.getReplyToUserId());
            }
        });
        
        // 批量获取用户信息
        Map<Long, UserEntity> userMap = getUserMap(userIds);
        
        // 批量获取当前用户的点赞状态
        Map<Long, Boolean> likedMap = new HashMap<>();
        if (currentUserId != null) {
            List<Long> likedCommentIds = postCommentLikeDao.listCommentIdsByUserId(currentUserId);
            likedCommentIds.forEach(commentId -> likedMap.put(commentId, true));
        }
        
        // 转换为响应对象
        List<CommentResponse> responseList = comments.stream()
                .map(comment -> buildCommentResponse(comment, userMap, likedMap, currentUserId, repliesMap, replyCountMap))
                .collect(Collectors.toList());
        
        return new PageResult<>(responseList, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publishComment(Long postId, CommentPublishRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        // 验证帖子是否存在
        AssertUtil.notNull(postDao.getById(postId), ResultCode.POST_NOT_FOUND);
        
        // 验证评论内容
        AssertUtil.notBlank(request.getContent(), ResultCode.COMMENT_CONTENT_EMPTY.getMessage());
        
        // 验证图片数量
        if (CollUtil.isNotEmpty(request.getImages())) {
            AssertUtil.isTrue(request.getImages().size() <= 3, ResultCode.COMMENT_IMAGES_EXCEED_LIMIT);
        }
        
        // 构建评论实体
        PostCommentEntity comment = PostCommentEntity.builder()
                .postId(postId)
                .userId(userId)
                .content(request.getContent())
                .images(CollUtil.isEmpty(request.getImages()) ? null : JSONUtil.toJsonStr(request.getImages()))
                .likeCount(0)
                .status(1)
                .build();
        
        // 判断是顶级评论还是次级回复
        if (request.getParentId() == null || request.getParentId() == 0) {
            // 顶级评论
            comment.setParentId(0L);
            comment.setReplyToUserId(null);
        } else {
            // 次级回复：验证父评论是否存在且为顶级评论
            PostCommentEntity parentComment = postCommentDao.getById(request.getParentId());
            AssertUtil.notNull(parentComment, ResultCode.COMMENT_PARENT_NOT_FOUND);
            AssertUtil.equals(0L, parentComment.getParentId(), ResultCode.COMMENT_PARENT_MUST_BE_TOP_LEVEL.getMessage());
            
            comment.setParentId(request.getParentId());
            comment.setReplyToUserId(request.getReplyToUserId());
        }
        
        // 保存评论
        boolean saved = postCommentDao.save(comment);
        AssertUtil.isTrue(saved, ResultCode.COMMENT_SAVE_ERROR);
        
        // 更新帖子的评论数（如果是顶级评论）
        if (comment.getParentId() == 0) {
            postDao.increaseCommentCount(postId);
        }
        
        // 记录日志
        log.info("评论发布成功：commentId={}, postId={}, userId={}, parentId={}", 
                comment.getId(), postId, userId, comment.getParentId());
        
        return comment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long commentId) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        // 查询评论是否存在
        PostCommentEntity comment = postCommentDao.getById(commentId);
        AssertUtil.notNull(comment, ResultCode.COMMENT_NOT_FOUND);
        AssertUtil.equals(1, comment.getStatus(), ResultCode.COMMENT_NOT_FOUND.getMessage());
        
        // 验证权限：只能撤销自己的评论
        AssertUtil.equals(userId, comment.getUserId(), ResultCode.COMMENT_NOT_AUTHORIZED_TO_DELETE.getMessage());
        
        // 验证时间限制：2分钟内
        LocalDateTime now = LocalDateTime.now();
        Duration duration = Duration.between(comment.getCreateTime(), now);
        AssertUtil.isTrue(duration.toMinutes() < COMMENT_DELETE_TIMEOUT_MINUTES, ResultCode.COMMENT_DELETE_TIMEOUT);
        
        // 软删除评论
        comment.setStatus(0);
        boolean deleted = postCommentDao.updateById(comment);
        AssertUtil.isTrue(deleted, ResultCode.COMMENT_DELETE_ERROR);
        
        // 如果是顶级评论，需要删除所有子评论
        if (comment.getParentId() == 0) {
            // 软删除所有子评论
            postCommentDao.deleteByParentId(commentId);
            
            // 更新帖子的评论数
            postDao.decreaseCommentCount(comment.getPostId());
        }
        
        // 记录日志
        log.info("评论撤销成功：commentId={}, userId={}", commentId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likeComment(Long commentId) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        // 验证评论是否存在
        PostCommentEntity comment = postCommentDao.getById(commentId);
        AssertUtil.notNull(comment, ResultCode.COMMENT_NOT_FOUND);
        AssertUtil.equals(1, comment.getStatus(), ResultCode.COMMENT_NOT_FOUND.getMessage());

        // 判断是否已点赞
        boolean liked = postCommentLikeDao.existsByCommentIdAndUserId(commentId, userId);
        AssertUtil.isFalse(liked, ResultCode.COMMENT_ALREADY_LIKED);
        
        // 保存点赞记录
        PostCommentLikeEntity likeEntity = PostCommentLikeEntity.from(commentId, userId);
        boolean saved = postCommentLikeDao.save(likeEntity);
        AssertUtil.isTrue(saved, ResultCode.COMMENT_LIKE_ERROR);
        
        // 增加评论点赞数
        boolean increased = postCommentDao.increaseLikeCount(commentId);
        AssertUtil.isTrue(increased, ResultCode.COMMENT_LIKE_ERROR);
        
        // 记录日志
        log.info("评论点赞成功：commentId={}, userId={}", commentId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlikeComment(Long commentId) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        // 验证评论是否存在
        PostCommentEntity comment = postCommentDao.getById(commentId);
        AssertUtil.notNull(comment, ResultCode.COMMENT_NOT_FOUND);
        
        // 判断是否已点赞
        boolean liked = postCommentLikeDao.existsByCommentIdAndUserId(commentId, userId);
        AssertUtil.isTrue(liked, ResultCode.COMMENT_NOT_LIKED);
        
        // 删除点赞记录
        boolean deleted = postCommentLikeDao.deleteByCommentIdAndUserId(commentId, userId);
        AssertUtil.isTrue(deleted, ResultCode.COMMENT_UNLIKE_ERROR);
        
        // 减少评论点赞数
        boolean decreased = postCommentDao.decreaseLikeCount(commentId);
        AssertUtil.isTrue(decreased, ResultCode.COMMENT_UNLIKE_ERROR);
        
        // 记录日志
        log.info("取消评论点赞成功：commentId={}, userId={}", commentId, userId);
    }
    
    @Override
    public PageResult<CommentReplyResponse> getReplyList(Long commentId, Integer pageNum, Integer pageSize) {
        // 验证父评论是否存在
        PostCommentEntity parentComment = postCommentDao.getById(commentId);
        AssertUtil.notNull(parentComment, ResultCode.COMMENT_NOT_FOUND);
        AssertUtil.equals(1, parentComment.getStatus(), ResultCode.COMMENT_NOT_FOUND.getMessage());
        
        // 验证是否为顶级评论
        AssertUtil.equals(0L, parentComment.getParentId(), ResultCode.COMMENT_PARENT_MUST_BE_TOP_LEVEL.getMessage());
        
        // 获取当前用户ID
        Long currentUserId = UserContextHolder.getUserId();
        AssertUtil.notNull(currentUserId, ResultCode.NO_LOGIN);
        
        // 分页查询子评论
        Page<PostCommentEntity> page = postCommentDao.pageByParentId(commentId, pageNum, pageSize);
        List<PostCommentEntity> replies = page.getRecords();
        
        if (CollUtil.isEmpty(replies)) {
            return new PageResult<>(Collections.emptyList(), 0L, (long) pageNum, (long) pageSize);
        }
        
        // 收集所有需要查询的用户ID（包括评论者和被回复者）
        Set<Long> userIds = new HashSet<>();
        replies.forEach(reply -> {
            userIds.add(reply.getUserId());
            if (reply.getReplyToUserId() != null) {
                userIds.add(reply.getReplyToUserId());
            }
        });
        
        // 批量获取用户信息
        Map<Long, UserEntity> userMap = getUserMap(userIds);
        
        // 批量获取当前用户的点赞状态
        Map<Long, Boolean> likedMap = new HashMap<>();
        if (currentUserId != null) {
            List<Long> likedCommentIds = postCommentLikeDao.listCommentIdsByUserId(currentUserId);
            likedCommentIds.forEach(id -> likedMap.put(id, true));
        }
        
        // 转换为响应对象
        List<CommentReplyResponse> responseList = replies.stream()
                .map(reply -> buildReplyResponse(reply, userMap, likedMap, currentUserId))
                .collect(Collectors.toList());
        
        return new PageResult<>(responseList, page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * 构建评论响应对象
     * 
     * @param comment 评论实体
     * @param userMap 用户信息Map
     * @param likedMap 点赞状态Map
     * @param currentUserId 当前用户ID
     * @param repliesMap 子评论Map（已按父评论ID分组）
     * @param replyCountMap 子评论数量Map
     * @return 评论响应对象
     */
    private CommentResponse buildCommentResponse(PostCommentEntity comment, 
                                                   Map<Long, UserEntity> userMap,
                                                   Map<Long, Boolean> likedMap,
                                                   Long currentUserId,
                                                   Map<Long, List<PostCommentEntity>> repliesMap,
                                                   Map<Long, Long> replyCountMap) {
        // 获取评论用户信息
        UserEntity user = userMap.get(comment.getUserId());
        
        // 从Map中获取该评论的回复列表（已经批量查询过了）
        List<PostCommentEntity> replies = repliesMap.getOrDefault(comment.getId(), Collections.emptyList());
        Long replyCount = replyCountMap.getOrDefault(comment.getId(), 0L);
        
        // 构建回复响应列表（只显示前3条）
        List<CommentReplyResponse> replyResponses = replies.stream()
                .limit(DEFAULT_REPLY_COUNT)
                .map(reply -> buildReplyResponse(reply, userMap, likedMap, currentUserId))
                .collect(Collectors.toList());
        
        // 判断是否可撤销（2分钟内且是自己的评论）
        boolean canDelete = false;
        if (currentUserId != null && Objects.equals(currentUserId, comment.getUserId())) {
            Duration duration = Duration.between(comment.getCreateTime(), LocalDateTime.now());
            canDelete = duration.toMinutes() < COMMENT_DELETE_TIMEOUT_MINUTES;
        }
        
        // 解析图片列表
        List<String> images = parseImages(comment.getImages());
        
        return CommentResponse.builder()
                .commentId(comment.getId())
                .postId(comment.getPostId())
                .userId(comment.getUserId())
                .username(user != null ? user.getUsername() : null)
                .nickname(user != null ? user.getNickname() : null)
                .avatar(user != null ? user.getAvatar() : null)
                .content(comment.getContent())
                .images(images)
                .likeCount(comment.getLikeCount())
                .liked(likedMap.getOrDefault(comment.getId(), false))
                .replyCount(replyCount.intValue())
                .createTime(comment.getCreateTime())
                .canDelete(canDelete)
                .replies(replyResponses)
                .build();
    }

    /**
     * 构建回复响应对象
     * 
     * @param reply 回复实体
     * @param userMap 用户信息Map
     * @param likedMap 点赞状态Map
     * @param currentUserId 当前用户ID
     * @return 回复响应对象
     */
    private CommentReplyResponse buildReplyResponse(PostCommentEntity reply,
                                                     Map<Long, UserEntity> userMap,
                                                     Map<Long, Boolean> likedMap,
                                                     Long currentUserId) {
        // 获取回复用户信息
        UserEntity user = userMap.get(reply.getUserId());
        
        // 获取被回复用户信息
        UserEntity replyToUser = reply.getReplyToUserId() != null ? 
                userMap.get(reply.getReplyToUserId()) : null;
        
        // 判断是否可撤销
        boolean canDelete = false;
        if (currentUserId != null && Objects.equals(currentUserId, reply.getUserId())) {
            Duration duration = Duration.between(reply.getCreateTime(), LocalDateTime.now());
            canDelete = duration.toMinutes() < COMMENT_DELETE_TIMEOUT_MINUTES;
        }
        
        // 解析图片列表
        List<String> images = parseImages(reply.getImages());
        
        return CommentReplyResponse.builder()
                .commentId(reply.getId())
                .parentId(reply.getParentId())
                .userId(reply.getUserId())
                .username(user != null ? user.getUsername() : null)
                .nickname(user != null ? user.getNickname() : null)
                .avatar(user != null ? user.getAvatar() : null)
                .replyToUserId(reply.getReplyToUserId())
                .replyToUsername(replyToUser != null ? replyToUser.getUsername() : null)
                .replyToNickname(replyToUser != null ? replyToUser.getNickname() : null)
                .content(reply.getContent())
                .images(images)
                .likeCount(reply.getLikeCount())
                .liked(likedMap.getOrDefault(reply.getId(), false))
                .createTime(reply.getCreateTime())
                .canDelete(canDelete)
                .build();
    }

    /**
     * 批量获取用户信息Map
     * 
     * @param userIds 用户ID集合
     * @return 用户信息Map
     */
    private Map<Long, UserEntity> getUserMap(Set<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        
        // 批量查询用户信息
        List<UserEntity> users = userDao.getListByIds(new ArrayList<>(userIds));
        
        // 转换为Map
        return users.stream()
                .collect(Collectors.toMap(UserEntity::getId, user -> user));
    }

    /**
     * 解析图片JSON字符串为列表
     * 
     * @param imagesJson 图片JSON字符串
     * @return 图片列表
     */
    private List<String> parseImages(String imagesJson) {
        if (imagesJson == null || imagesJson.isEmpty()) {
            return Collections.emptyList();
        }
        
        try {
            return JSONUtil.toList(imagesJson, String.class);
        } catch (Exception e) {
            log.warn("解析评论图片失败：{}", imagesJson, e);
            return Collections.emptyList();
        }
    }
}