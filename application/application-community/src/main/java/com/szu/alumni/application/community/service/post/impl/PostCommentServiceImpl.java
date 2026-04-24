package com.szu.alumni.application.community.service.post.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.community.service.post.PostCommentService;
import com.szu.alumni.application.community.service.recommend.UserBehaviorService;
import com.szu.alumni.application.community.util.HotScoreUtil;
import com.szu.alumni.component.common.entity.recommend.UserBehaviorEntity;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.post.request.*;
import com.szu.alumni.component.common.dto.post.response.ReplyCommentResponse;
import com.szu.alumni.component.common.dto.post.response.TopCommentResponse;
import com.szu.alumni.component.common.entity.post.PostCommentEntity;
import com.szu.alumni.component.common.entity.post.PostCommentLikeEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.kafka.post.producer.CommentKafkaProducer;
import com.szu.alumni.component.repository.dao.post.PostCommentDao;
import com.szu.alumni.component.repository.dao.post.PostCommentLikeDao;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.component.wx.service.WxContentSecurityService;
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
 * 提供评论的增删改查、点赞 置顶等功能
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
    private final RedisClient redisClient;
    private final RBloomFilter<Long> postDetailCachePenetrationBloomFilter;
    private final CommentKafkaProducer commentKafkaProducer;
    private final HotScoreUtil hotScoreUtil;
    // 内容安全服务
    private final WxContentSecurityService wxContentSecurityService;
    // 行为埋点服务：评论是用户对帖子强兴趣的信号，记录后用于优化推荐画像
    private final UserBehaviorService userBehaviorService;

    private static final Double TopHotScore = Double.MAX_VALUE;

    @Override
    public PageResult<TopCommentResponse> getTopCommentPage(TopCommentPageRequest request) {
        Long postId = request.getPostId();
        int pageNum = request.getCurrent();
        int pageSize = request.getSize();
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

        // 收集所有需要查询的用户ID（评论者）
        Set<Long> userIds = comments.stream()
                .map(PostCommentEntity::getUserId)
                .collect(Collectors.toSet());

        // 批量获取用户信息
        Map<Long, UserEntity> userMap = getUserMap(userIds);
        
        // 批量获取当前用户的点赞状态
        Map<Long, Boolean> likedMap = new HashMap<>();
        if (currentUserId != null) {
            List<Long> likedCommentIds = postCommentLikeDao.listCommentIdsByUserId(currentUserId);
            likedCommentIds.forEach(commentId -> likedMap.put(commentId, true));
        }
        
        // 转换为响应对象
        List<TopCommentResponse> responseList = comments.stream()
                .map(comment -> buildCommentResponse(comment, userMap, likedMap))
                .collect(Collectors.toList());
        
        return new PageResult<>(responseList, page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * 分页展开获取一级评论的回复评论
     * 回复评论 path路径
     * @param request 分页请求
     */
    @Override
    public PageResult<ReplyCommentResponse> getReplyCommentPage(ReplyCommentPageRequest request) {

        // 获取帖子ID
        Long postId = request.getPostId();
        Long rootId = request.getRootId();
        int pageNum = request.getCurrent();
        int pageSize = request.getSize();

        // 验证帖子是否存在
        AssertUtil.notNull(postDao.getById(postId), ResultCode.POST_NOT_FOUND);

        // 获取当前用户ID
        Long currentUserId = UserContextHolder.getUserId();
        AssertUtil.notNull(currentUserId, ResultCode.NO_LOGIN);

        // 分页查询一级评论的回复评论
        Page<PostCommentEntity> postCommentEntityPage = postCommentDao.pageByRootId(postId,rootId, pageNum, pageSize);
        List<PostCommentEntity> comments = postCommentEntityPage.getRecords();

        if(CollUtil.isEmpty(postCommentEntityPage.getRecords())){
            return new PageResult<>(Collections.emptyList(), 0L, (long) pageNum, (long) pageSize);
        }

        // 收集所有需要查询的用户ID
        Set<Long> userIds = comments.stream()
                .map(PostCommentEntity::getUserId)
                .collect(Collectors.toSet());

        // 批量获取用户信息
        Map<Long, UserEntity> userMap = getUserMap(userIds);

        // 批量获取当前用户的点赞状态
        Map<Long, Boolean> likedMap = new HashMap<>();
        if (currentUserId != null) {
            List<Long> likedCommentIds = postCommentLikeDao.listCommentIdsByUserId(currentUserId);
            likedCommentIds.forEach(commentId -> likedMap.put(commentId, true));
        }

        // 转换为响应对象
        List<ReplyCommentResponse> responseList = comments.stream()
                .map(comment -> buildReplyResponse(comment, userMap, likedMap))
                .toList();

        return new PageResult<>(responseList, postCommentEntityPage.getTotal(), postCommentEntityPage.getCurrent(), postCommentEntityPage.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publishTopComment(TopCommentPublishRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        UserEntity user = userDao.getById(userId);
        AssertUtil.notNull(user, ResultCode.USER_NOT_FOUND);

        Integer checkResult = wxContentSecurityService.checkTextSecurity(request.getContent(), user.getWxOpenid());
        AssertUtil.isTrue(checkResult == 1, ResultCode.COMMENT_CONTENT_ILLEGAL);


        // 获取帖子ID
        Long postId = request.getPostId();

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
                .images(request.getImages())
                .likeCount(0)
                .replyCount(0)
                .hotScore(hotScoreUtil.initHotScore())
                .path(generatePath(postId, null))
                .status(1)
                .build();

        // 保存评论
        boolean saved = postCommentDao.save(comment);
        AssertUtil.isTrue(saved, ResultCode.COMMENT_SAVE_ERROR);

        // 更新帖子的评论数（如果是顶级评论）
        postDao.increaseCommentCount(postId);

        // 异步埋点：评论是比点赞更强的兴趣信号（权重3.0），记录后用于推荐画像构建
        userBehaviorService.recordBehaviorAsync(userId, UserBehaviorEntity.ActionType.COMMENT, postId);

        // 记录日志
        log.info("评论发布成功：commentId={}, postId={}, userId={}",
                comment.getId(), postId, userId);
        return comment.getId();
    }

    /**
     * 回复评论
     *
     * @param request 回复评论请求
     * @return 新增的评论ID
     */
    @Override
    public Long publishReplyComment(ReplyCommentPublishRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        UserEntity user = userDao.getById(userId);
        AssertUtil.notNull(user, ResultCode.USER_NOT_FOUND);

        Integer checkResult = wxContentSecurityService.checkTextSecurity(request.getContent(), user.getWxOpenid());
        AssertUtil.isTrue(checkResult == 1, ResultCode.COMMENT_CONTENT_ILLEGAL);

        // 获取帖子ID
        Long postId = request.getPostId();

        // 验证帖子是否存在
        AssertUtil.notNull(postDao.getById(postId), ResultCode.POST_NOT_FOUND);

        // 获取一级评论ID
        Long rootId = request.getRootId();
        PostCommentEntity rootComment = postCommentDao.getById(rootId);
        // 验证一级评论是否存在
        AssertUtil.notNull(rootComment, ResultCode.COMMENT_NOT_FOUND);

        // 获取父级评论ID
        Long parentId = request.getParentId();

        // 验证父级评论是否存在
        PostCommentEntity parentComment = postCommentDao.getById(parentId);
        AssertUtil.notNull(parentComment, ResultCode.COMMENT_NOT_FOUND);

        // 验证评论内容
        AssertUtil.notBlank(request.getContent(), ResultCode.COMMENT_CONTENT_EMPTY.getMessage());

        // 验证图片数量
        if (CollUtil.isNotEmpty(request.getImages())) {
            AssertUtil.isTrue(request.getImages().size() <= 3, ResultCode.COMMENT_IMAGES_EXCEED_LIMIT);
        }

        // 构建评论实体
        PostCommentEntity comment = PostCommentEntity.builder()
                .postId(postId)
                .rootId(rootId)
                .parentId(parentId)
                .userId(userId)
                .replyToUserId(parentComment.getUserId())
                .content(request.getContent())
                .images(request.getImages())
                .likeCount(0)
                .replyCount(0)
                .hotScore(hotScoreUtil.initHotScore())
                .path(generatePath(postId, parentId))
                .status(1)
                .build();

        // 保存评论
        boolean saved = postCommentDao.save(comment);
        AssertUtil.isTrue(saved, ResultCode.COMMENT_SAVE_ERROR);

        // 更新一级评论的回复数
        commentKafkaProducer.sendCommentReplyCountMessage(rootId, 1);

        // 更新父评论的回复数
        if(!parentId.equals(rootId))
            commentKafkaProducer.sendCommentReplyCountMessage(parentId, 1);

        // 更新帖子的评论数（如果是顶级评论）
        postDao.increaseCommentCount(postId);

        // 更新一级评论热度分 减少更新频率避免每次更新
        if(rootComment.getReplyCount() % 5 == 0){
            // 不准确更新热度分
            Double hotScore = hotScoreUtil.calculateHotScore(rootComment.getLikeCount(), rootComment.getReplyCount(), rootComment.getCreateTime());
            commentKafkaProducer.sendCommentHotScoreMessage(rootId,hotScore);
        }

        // 异步埋点：回复评论同样是强兴趣信号，针对帖子（非评论）记录COMMENT行为
        userBehaviorService.recordBehaviorAsync(userId, UserBehaviorEntity.ActionType.COMMENT, postId);

        // 记录日志
        log.info("评论发布成功：commentId={}, postId={}, userId={}, parentId={}",
                comment.getId(), postId, userId, request.getParentId());
        return comment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean likeComment(Long commentId) {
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

        // 若为一级评论，更新热度分 避免每次更新
        if(comment.getRootId() == 0 && comment.getLikeCount() % 10 == 0){
            // 不准确更新热度分
            Double hotScore = hotScoreUtil.calculateHotScore(comment.getLikeCount(), comment.getReplyCount(), comment.getCreateTime());
            commentKafkaProducer.sendCommentHotScoreMessage(commentId,hotScore);
        }

        // 记录日志
        log.info("评论点赞成功：commentId={}, userId={}", commentId, userId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean unlikeComment(Long commentId) {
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
        return true;
    }

    /**
     * 置顶评论
     *
     * @param request 置顶请求
     * @return 置顶结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean topComment(TopCommentActionRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        // 判断权限 帖子所有者可置顶
        AssertUtil.equals(userId, postDao.getById(request.getPostId()).getUserId(), "无置顶权限");

        // 判断评论是否为一级评论
        PostCommentEntity comment = postCommentDao.getById(request.getCommentId());
        AssertUtil.notNull(comment, ResultCode.COMMENT_NOT_FOUND);
        AssertUtil.isTrue(comment.getRootId()==0, ResultCode.COMMENT_TOP_LEVEL_ONLY);
        // 判断帖子是否已有置顶评论
        PostCommentEntity existsTopComment = postCommentDao.existsTopComment(request.getPostId());
        if(existsTopComment != null){
            // 取消之前置顶
            existsTopComment.setHotScore(hotScoreUtil.calculateHotScore(existsTopComment.getLikeCount(), existsTopComment.getReplyCount(), existsTopComment.getCreateTime()));
            postCommentDao.updateById(existsTopComment);
        }
        // 置顶新评论
        comment.setHotScore(TopHotScore);
        return postCommentDao.updateById(comment);
    }

    /**
     * 取消置顶评论
     *
     * @param request 取消置顶请求
     * @return 取消置顶结果
     */
    @Override
    public Boolean cancelTopComment(TopCommentActionRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        // 获取帖子ID
        Long postId = request.getPostId();
        // 获取帖子所有者ID
        Long ownerId = postDao.getById(postId).getUserId();
        // 验证权限 帖子所有者可取消置顶
        AssertUtil.equals(userId, ownerId, "无取消置顶权限");

        // 取消置顶
        PostCommentEntity comment = postCommentDao.getById(request.getCommentId());
        comment.setHotScore(hotScoreUtil.calculateHotScore(comment.getLikeCount(), comment.getReplyCount(), comment.getCreateTime()));
        return postCommentDao.updateById(comment);
    }



    /**
     * 生成path（Redis原子递增）
     */
    private String generatePath(Long postId, Long parentId) {

        if (parentId == null) {
            // 顶级评论
            Long seq = redisClient.incr("post:" + postId + ":top_seq");
            return String.format("%05d", seq);
        } else {
            // 子评论
            String path = postCommentDao.getParentCommentPath(parentId).getPath();
            long seq = redisClient.incr("comment:" + parentId + ":reply_seq");
            return path + "." + String.format("%05d", seq);
        }
    }

    /**
     * 构建顶级评论响应对象
     * 
     * @param comment 评论实体
     * @param userMap 用户信息Map
     * @param likedMap 点赞状态Map
     * @return 评论响应对象
     */
    private TopCommentResponse buildCommentResponse(PostCommentEntity comment,
                                                    Map<Long, UserEntity> userMap,
                                                    Map<Long, Boolean> likedMap) {
        // 获取评论用户信息
        UserEntity user = userMap.get(comment.getUserId());

        // 解析图片列表
        List<String> images = comment.getImages();
        
        return TopCommentResponse.builder()
                .commentId(comment.getId())
                .postId(comment.getPostId())
                .userId(comment.getUserId())
                .nickname(user != null ? user.getNickname() : null)
                .avatar(user != null ? user.getAvatar() : null)
                .content(comment.getContent())
                .images(images)
                .likeCount(comment.getLikeCount())
                .liked(likedMap.getOrDefault(comment.getId(), false))
                .replyCount(comment.getReplyCount())
                .isTopComment(comment.getHotScore().equals(TopHotScore)) // 判断是否是置顶评论
                .createTime(comment.getCreateTime())
                .build();
    }

    /**
     * 构建回复评论响应对象
     * 
     * @param reply 回复实体
     * @param userMap 用户信息Map
     * @param likedMap 点赞状态Map
     * @return 回复响应对象
     */
    private ReplyCommentResponse buildReplyResponse(PostCommentEntity reply,
                                                    Map<Long, UserEntity> userMap,
                                                    Map<Long, Boolean> likedMap) {
        // 获取回复用户信息
        UserEntity user = userMap.get(reply.getUserId());
        
        // 获取被回复用户信息
        UserEntity replyToUser = reply.getReplyToUserId() != null ? 
                userMap.get(reply.getReplyToUserId()) : null;

        // 解析图片列表
        List<String> images = reply.getImages();
        
        return ReplyCommentResponse.builder()
                .commentId(reply.getId())
                .parentId(reply.getParentId())
                .userId(reply.getUserId())
                .nickname(user != null ? user.getNickname() : null)
                .avatar(user != null ? user.getAvatar() : null)
                .replyToUserId(reply.getReplyToUserId())
                .replyToNickname(replyToUser != null ? replyToUser.getNickname() : null)
                .content(reply.getContent())
                .images(images)
                .likeCount(reply.getLikeCount())
                .liked(likedMap.getOrDefault(reply.getId(), false))
                .createTime(reply.getCreateTime())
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
}