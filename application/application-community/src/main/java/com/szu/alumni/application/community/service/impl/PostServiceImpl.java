package com.szu.alumni.application.community.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.community.service.PostService;
import com.szu.alumni.component.aop.annotation.CacheDoubleDelete;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.template.CacheAsyncHelper;
import com.szu.alumni.component.cache.template.RedissonLockTemplate;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.post.request.PostPublishRequest;
import com.szu.alumni.component.common.dto.post.request.PostQueryRequest;
import com.szu.alumni.component.common.dto.post.response.PostDetailResponse;
import com.szu.alumni.component.common.dto.post.response.PostResponse;
import com.szu.alumni.component.common.entity.post.ContentBlock;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.enums.ContentBlockTypeEnum;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.post.PostLikeDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 帖子服务实现类
 * 提供帖子的增删改查、点赞、评论等功能
 * 包含缓存优化和性能优化
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostDao postDao;
    private final PostLikeDao postLikeDao;
    private final RedisClient redisClient;
    private final CacheAsyncHelper cacheAsyncHelper;
    private final RedissonLockTemplate redissonLockTemplate;
    private final RBloomFilter<Long> postDetailCachePenetrationBloomFilter;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publishPost(PostPublishRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 记录日志
        log.info("用户 {} 发布帖子：title={}", userId, request.getTitle());

        PostEntity postEntity = buildPostEntity(request, userId);

        // 保存到数据库
        boolean saved = postDao.save(postEntity);
        AssertUtil.isTrue(saved, ResultCode.POST_SAVE_ERROR);

        // 添加布隆过滤器
        boolean add = postDetailCachePenetrationBloomFilter.add(postEntity.getId());
        AssertUtil.isTrue(add, ResultCode.POST_SAVE_ERROR);

        // 记录成功日志
        log.info("帖子发布成功：postId={}", postEntity.getId());
        
        return postEntity.getId();
    }

    @Override
    public PageResult<PostResponse> getPostList(PostQueryRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 分页查询
        Page<PostEntity> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<PostEntity> resultPage = postDao.pagePosts(page, request);

        // 填充内容预览
        List<PostResponse> voList = resultPage.getRecords().stream()
                .map(post -> {
                    PostResponse postResponse = BeanUtil.copyProperties(post, PostResponse.class);
                    postResponse.setContentPreview(post.getContent().substring(0, 100));
                    postResponse.setIsLiked(checkIsLiked(post.getId(), userId));
                    return postResponse;
                })
                .toList();

        // 构建分页结果
        return new PageResult<>(voList, resultPage.getTotal(), resultPage.getCurrent(), resultPage.getSize());
    }

    @Override
    public PostDetailResponse getPostDetail(Long postId) {
        // 通过布隆过滤器快速判断
        AssertUtil.isTrue(postDetailCachePenetrationBloomFilter.contains(postId), ResultCode.POST_NOT_FOUND);

        // 构建缓存Key
        String cacheKey = CacheConstants.getPostDetailCacheKey(postId);
        
        // 尝试从缓存获取
        PostDetailResponse cachedDetail = redisClient.get(cacheKey, PostDetailResponse.class);
        if (cachedDetail != null) {
            // 缓存命中：异步增加浏览次数
            cacheAsyncHelper.execute(() -> postDao.increaseViewCount(cachedDetail.getPostId()));
        } else {
            // 缓存未命中
            redissonLockTemplate.tryExecuteWithLock(
                    CacheConstants.getPostDetailLockCacheKey(postId),
                    500L,
                    () -> getPostDetailFromDb(postId),
                    () -> redisClient.get(cacheKey, PostDetailResponse.class)
            );
        }
        // 填充点赞信息、操作权限信息
        enrichPostDetail(cachedDetail);
        // 返回结果
        return cachedDetail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheDoubleDelete(key = CacheConstants.POST_DETAIL_CACHE_PREFIX + "#{postId}")
    public void updatePost(Long postId, PostPublishRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        // 查询帖子
        PostEntity post = postDao.getById(postId);
        AssertUtil.isTrue(post != null && PostStatusEnum.isNormal(post.getStatus()), ResultCode.POST_NOT_FOUND);

        // 权限校验：只能编辑自己的帖子
        AssertUtil.isTrue(Objects.equals(post.getUserId(), userId), ResultCode.POST_NOT_AUTHORIZED_TO_EDIT);

        PostEntity postEntity = buildPostEntity(request, userId);
        postEntity.setId(postId);

        // 保存到数据库
        boolean updated = postDao.updateById(post);
        AssertUtil.isTrue(updated, ResultCode.POST_UPDATE_ERROR);

        // 记录日志
        log.info("帖子更新成功：postId={}", postId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePost(Long postId) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 查询帖子
        PostEntity post = postDao.getById(postId);
        AssertUtil.isTrue(post != null && PostStatusEnum.isNormal(post.getStatus()), ResultCode.POST_NOT_FOUND);

        // 权限校验：只能编辑自己的帖子
        AssertUtil.isTrue(Objects.equals(post.getUserId(), userId), ResultCode.POST_NOT_AUTHORIZED_TO_DELETE);
        
        // 软删除
        boolean removed = postDao.removeById(post);
        AssertUtil.isTrue(removed, ResultCode.POST_DELETE_ERROR);
        
        redisClient.delete(CacheConstants.getPostDetailCacheKey(postId));
        // 记录日志
        log.info("帖子删除成功：postId={}", postId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void topPost(Long postId) {
        // TODO: 权限校验：需要班级档长或管理员权限
        /*
        // 查询帖子
        PostEntity post = postDao.getById(postId);
        if (post == null || PostStatusEnum.isDeleted(post.getStatus())) {
            throw new RuntimeException("帖子不存在或已被删除");
        }
        
        // 置顶
        post.setIsTop(1);
        post.setTopTime(LocalDateTime.now());
        
        boolean updated = postDao.updateById(post);
        if (!updated) {
            throw new RuntimeException("置顶失败");
        }
        
        // 清除缓存
        clearPostCache(postId);
        clearPostListCacheAsync();
        
        // 记录日志
        log.info("帖子置顶成功：postId={}", postId);*/
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void untopPost(Long postId) {
        // TODO: 权限校验
        
        /*// 查询帖子
        PostEntity post = postDao.getById(postId);
        if (post == null || PostStatusEnum.isDeleted(post.getStatus())) {
            throw new RuntimeException("帖子不存在或已被删除");
        }
        
        // 取消置顶
        post.setIsTop(0);
        post.setTopTime(null);
        
        boolean updated = postDao.updateById(post);
        if (!updated) {
            throw new RuntimeException("取消置顶失败");
        }
        
        // 清除缓存
        clearPostCache(postId);
        clearPostListCacheAsync();
        
        // 记录日志
        log.info("取消置顶成功：postId={}", postId);*/
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likePost(Long postId) {
        /*// 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        
        // 检查是否已点赞（先从缓存检查）
        String likeCacheKey = CACHE_POST_LIKE + postId + ":" + userId;
        Boolean cachedLike = redisClient.get(likeCacheKey, Boolean.class);
        if (Boolean.TRUE.equals(cachedLike)) {
            throw new RuntimeException("您已经点过赞了");
        }
        
        // 从数据库检查
        boolean exists = postLikeDao.existsByPostIdAndUserId(postId, userId);
        if (exists) {
            // 更新缓存
            redisClient.set(likeCacheKey, true, CACHE_POST_LIKE_TTL);
            throw new RuntimeException("您已经点过赞了");
        }
        
        // 添加点赞记录
        PostLikeEntity like = PostLikeEntity.builder()
                .postId(postId)
                .userId(userId)
                .build();
        boolean saved = postLikeDao.save(like);
        if (!saved) {
            throw new RuntimeException("点赞失败");
        }
        
        // 增加帖子点赞数
        boolean increased = postDao.increaseLikeCount(postId);
        if (!increased) {
            throw new RuntimeException("更新点赞数失败");
        }
        
        // 更新缓存
        redisClient.set(likeCacheKey, true, CACHE_POST_LIKE_TTL);
        
        // 清除帖子详情缓存（点赞数变化）
        clearPostCache(postId);
        
        // 记录日志
        log.info("点赞成功：userId={}, postId={}", userId, postId);*/
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlikePost(Long postId) {
        // TODO: 待实现
        /*// 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        
        // 删除点赞记录
        boolean removed = postLikeDao.deleteByPostIdAndUserId(postId, userId);
        if (!removed) {
            throw new RuntimeException("您还没有点赞");
        }
        
        // 减少帖子点赞数
        boolean decreased = postDao.decreaseLikeCount(postId);
        if (!decreased) {
            throw new RuntimeException("更新点赞数失败");
        }
        
        // 清除点赞状态缓存
        String likeCacheKey = CACHE_POST_LIKE + postId + ":" + userId;
        redisClient.delete(likeCacheKey);
        
        // 清除帖子详情缓存
        clearPostCache(postId);
        
        // 记录日志
        log.info("取消点赞成功：userId={}, postId={}", userId, postId);*/
    }

    @Override
    public PageResult<PostResponse> getMyLikedPosts(Integer pageNum, Integer pageSize) {
        // TODO: 待实现
        return null;
        /*// 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        
        // 查询用户点赞的帖子ID列表
        List<Long> postIds = postLikeDao.listPostIdsByUserId(userId);
        if (postIds == null || postIds.isEmpty()) {
            return new PageResult<>(
                    List.of(),
                    0L,
                    (long) pageNum,
                    (long) pageSize
            );
        }
        
        // 分页处理
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, postIds.size());
        List<Long> pagedPostIds = postIds.subList(start, end);
        
        // 批量查询帖子
        List<PostEntity> posts = postDao.listByIds(pagedPostIds);
        
        // 转换为VO
        List<PostResponse> voList = postConverter.toVOList(posts);
        
        // 填充用户信息等
        enrichPostList(voList);
        
        // 构建分页结果（使用 common 中的 PageResult 构造函数）
        return new PageResult<>(
                voList,
                (long) postIds.size(),
                (long) pageNum,
                (long) pageSize
        );*/
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sharePost(Long postId) {
        /*// 查询帖子
        PostEntity post = postDao.getById(postId);
        if (post == null || PostStatusEnum.isDeleted(post.getStatus())) {
            throw new RuntimeException("帖子不存在或已被删除");
        }
        
        // 增加分享数
        boolean updated = postDao.increaseShareCount(postId);
        if (!updated) {
            throw new RuntimeException("更新分享数失败");
        }
        
        // 清除帖子详情缓存
        clearPostCache(postId);
        
        // 记录日志
        log.info("分享成功：postId={}", postId);*/
    }

    // ========== 私有方法 ==========

    /**
     * 构建帖子数据库实体
     */
    private PostEntity buildPostEntity(PostPublishRequest request, Long userId) {
        // 提取纯文本内容（用于搜索和摘要）
        String plainText = extractPlainText(request.getContentBlocks());

        // 统计图片和视频数量
        Integer imageCount = (int) request.getContentBlocks().stream()
                .filter(block -> ContentBlockTypeEnum.IMAGE == block.getType())
                .count();
        Integer videoCount = (int) request.getContentBlocks().stream()
                .filter(block -> ContentBlockTypeEnum.VIDEO == block.getType())
                .count();

        // 构建帖子实体
        PostEntity post = BeanUtil.copyProperties(request, PostEntity.class);
        return post.setUserId(userId).setContent(plainText).setImageCount(imageCount).setVideoCount(videoCount);
    }


    /**
     * 提取纯文本内容（用于搜索和摘要）
     */
    private String extractPlainText(List<ContentBlock> contentBlocks) {
        return contentBlocks.stream()
                .filter(block -> ContentBlockTypeEnum.TEXT.equals(block.getType()))
                .map(ContentBlock::getContent)
                .collect(Collectors.joining("\n"));
    }

    /**
     * 从数据库获取帖子详情并缓存
     */
    private PostDetailResponse getPostDetailFromDb(Long postId) {
        // 构建缓存Key
        String cacheKey = CacheConstants.getPostDetailCacheKey(postId);
        // 从数据库查询
        PostEntity post = postDao.getById(postId);
        // 判空断言
        AssertUtil.notNull(post, ResultCode.POST_NOT_FOUND);
        // 拷贝属性
        PostDetailResponse detail = BeanUtil.copyProperties(post, PostDetailResponse.class);
        // 存入缓存
        redisClient.set(cacheKey, detail, CacheConstants.ExpireTime.POST_EXPIRE);
        // 返回
        return detail;
    }


    /**
     * 填充帖子列表信息（用户信息、点赞状态等）
     */
    private void enrichPostList(List<PostResponse> voList) {
        if (voList == null || voList.isEmpty()) {
            return;
        }
        
        // TODO: 批量查询用户信息、班级信息
        // TODO: 批量查询点赞状态
        
        Long currentUserId = UserContextHolder.getUserId();
        for (PostResponse vo : voList) {
            // 填充点赞状态
            if (currentUserId != null && vo.getPostId() != null) {
                vo.setIsLiked(checkIsLiked(vo.getPostId(), currentUserId));
            } else {
                vo.setIsLiked(false);
            }
        }
    }

    /**
     * 填充帖子详情信息
     */
    private void enrichPostDetail(PostDetailResponse detail) {
        if (detail == null) {
            return;
        }

        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        boolean equals = Objects.equals(detail.getUserId(), userId);

        // 填充点赞信息、操作权限信息
        detail.setIsLiked(checkIsLiked(detail.getPostId(), userId))
            .setIsAuthor(equals)
            .setCanEdit(equals)
            .setCanDelete(equals);
    }

    /**
     * 检查当前用户是否已点赞
     */
    private Boolean checkIsLiked(Long postId, Long userId) {
        // 从Redis检查点赞状态
        String cacheKey = CacheConstants.getPostLikeCacheKey(postId);
        Set<Long> userIdSet = redisClient.sget(cacheKey, Long.class);
        if (ObjectUtils.isNotEmpty(userIdSet)) {
            return userIdSet.contains(userId);
        }

        // 从数据库查询是否点赞
        boolean isLiked = postLikeDao.existsByPostIdAndUserId(postId, userId);

        // 异步存入缓存
        cacheAsyncHelper.execute(() -> {
            List<Long> userIds = postLikeDao.listUserIdsByPostId(postId);
            redisClient.sset(cacheKey, userIds);
        });

        return isLiked;
    }
}

