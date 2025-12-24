package com.szu.alumni.application.community.service.post.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.community.service.post.PostModerationService;
import com.szu.alumni.application.community.service.post.PostService;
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
import com.szu.alumni.component.common.entity.post.PostReviewEntity;
import com.szu.alumni.component.common.enums.ContentBlockTypeEnum;
import com.szu.alumni.component.common.enums.PostActionEnum;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.common.utils.FindUtils;
import com.szu.alumni.component.kafka.post.producer.PostKafkaProducer;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.post.PostLikeDao;
import com.szu.alumni.component.repository.dao.post.PostReviewDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.BiFunction;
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
    private final PostReviewDao postReviewDao;
    private final CacheAsyncHelper cacheAsyncHelper;
    private final PostKafkaProducer postKafkaProducer;
    private final RedissonLockTemplate redissonLockTemplate;
    private final PostModerationService postModerationService;
    private final RBloomFilter<Long> postDetailCachePenetrationBloomFilter;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publishPost(PostPublishRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 记录日志
        log.info("用户 {} 发布帖子：title={}", userId, request.getTitle());

        // 构建帖子实体，状态设置为 REVIEWING（审核中）
        PostEntity postEntity = buildPostEntity(request, userId);
        postEntity.setStatus(PostStatusEnum.REVIEWING);

        // 保存到数据库
        boolean saved = postDao.save(postEntity);
        AssertUtil.isTrue(saved, ResultCode.POST_SAVE_ERROR);

        // 添加布隆过滤器
        boolean add = postDetailCachePenetrationBloomFilter.add(postEntity.getId());
        AssertUtil.isTrue(add, ResultCode.POST_SAVE_ERROR);

        // 记录成功日志
        log.info("帖子发布成功：postId={}，进入审核状态", postEntity.getId());

        // 触发异步审核（使用状态机）
        postModerationService.moderatePostAsync(postEntity);
        
        return postEntity.getId();
    }

    @Override
    public PageResult<PostResponse> getPostList(PostQueryRequest request, List<PostStatusEnum> postStatusEnumList) {
        // 分页查询
        Page<PostEntity> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<PostEntity> resultPage = postDao.pagePosts(page, request, postStatusEnumList);
        List<PostEntity> postEntities = resultPage.getRecords();

        // 转化为响应对象
        List<PostResponse> voList = convertToResponse(postEntities);

        // 构建分页结果
        return new PageResult<>(voList, resultPage.getTotal(), resultPage.getCurrent(), resultPage.getSize());
    }

    @Override
    public PostDetailResponse getPostDetail(Long postId, List<PostStatusEnum> postStatusEnumList) {
        // 通过布隆过滤器快速判断
        AssertUtil.isTrue(postDetailCachePenetrationBloomFilter.contains(postId), ResultCode.POST_NOT_FOUND);

        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 构建帖子详情缓存Key
        String cacheKey = CacheConstants.getPostDetailCacheKey(postId);
        // 构建浏览次数缓存Key
        String viewKey = CacheConstants.getPostViewCountKey(postId);
        // 构建点赞数缓存Key
        String likeKey = CacheConstants.getPostLikeCountKey(postId);

        // 尝试从缓存获取
        PostDetailResponse cachedDetail = redisClient.get(cacheKey, PostDetailResponse.class);
        // 缓存未命中，从数据库获取
        if (cachedDetail == null) {
            // 缓存未命中
            cachedDetail = redissonLockTemplate.tryExecuteWithLock(
                    CacheConstants.getPostDetailLockCacheKey(postId),
                    500L,
                    () -> rebuildPostDetailFromDb(cacheKey, postId),
                    () -> redisClient.get(cacheKey, PostDetailResponse.class)
            );
        }

        // 判断是不是作者
        boolean isAuthor = Objects.equals(cachedDetail.getUserId(), userId);

        // 状态不在在允许的列表中，返回对应的消息
        if (!postStatusEnumList.contains(cachedDetail.getStatus())) {
            switch (cachedDetail.getStatus()) {
                case PostStatusEnum.BLOCKED -> throw new BusinessException(ResultCode.POST_BLOCKED);
                case PostStatusEnum.REVIEWING -> throw new BusinessException(isAuthor ? ResultCode.POST_AUDITING : ResultCode.POST_NOT_FOUND);
                case PostStatusEnum.DELETED -> throw new BusinessException(isAuthor ? ResultCode.POST_DELETED : ResultCode.POST_NOT_FOUND);
            }
        }

        // 增加浏览次数
        Long increment = redisClient.increment(viewKey, CacheConstants.ExpireTime.POST_VIEW_COUNT_EXPIRE);
        // 发送浏览消息到 Kafka
        postKafkaProducer.sendViewMessage(postId, userId);
        
        // 获取点赞数
        Integer likedCount = redisClient.get(likeKey, Integer.class);

        // 填充浏览数、点赞信息、操作权限信息
        cachedDetail.setIsAuthor(isAuthor)
                .setCanEdit(isAuthor)
                .setCanDelete(isAuthor)
                .setViewCount(increment)
                .setIsLiked(checkIsLiked(postId, userId))
                .setLikeCount(likedCount != null ? likedCount : cachedDetail.getLikeCount());

        // 返回结果
        return cachedDetail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheDoubleDelete(key = "'alumni:post:detail:' + #postId")
    public void updatePost(Long postId, PostPublishRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        // 查询帖子
        PostEntity post = postDao.getById(postId);
        AssertUtil.isTrue(post != null && PostStatusEnum.isNormal(post.getStatus()), ResultCode.POST_NOT_FOUND);

        // 权限校验：只能编辑自己的帖子
        AssertUtil.isTrue(Objects.equals(post.getUserId(), userId), ResultCode.POST_NOT_AUTHORIZED_TO_EDIT);

        // 构建帖子实体(需要重新审核)
        PostEntity postEntity = buildPostEntity(request, userId);
        postEntity.setId(postId);
        postEntity.setStatus(PostStatusEnum.REVIEWING);

        // 保存到数据库
        boolean updated = postDao.updateById(postEntity);
        AssertUtil.isTrue(updated, ResultCode.POST_UPDATE_ERROR);

        // 触发异步审核（使用状态机）
        postModerationService.moderatePostAsync(postEntity);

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
        
        // 修改状态为删除
        post.setStatus(PostStatusEnum.DELETED);
        boolean removed = postDao.updateById(post);
        AssertUtil.isTrue(removed, ResultCode.POST_DELETE_ERROR);

        // 删除缓存
        redisClient.delete(
                CacheConstants.getPostDetailCacheKey(postId),
                CacheConstants.getPostViewCountKey(postId),
                CacheConstants.getPostLikeCountKey(postId),
                CacheConstants.getPostLikeBitmapKey(postId),
                CacheConstants.getUserLikePostsKey(userId));

        // 记录日志
        log.info("帖子删除成功：postId={}", postId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void topPost(Long postId) {
        // TODO:
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void untopPost(Long postId) {
        // TODO:
    }

    @Override
    public void likePost(Long postId) {
        // 点赞操作执行器
        likeAction(postId, PostActionEnum.LIKE, redisClient::likePost);
    }

    @Override
    public void unlikePost(Long postId) {
        // 点赞操作执行器
        likeAction(postId, PostActionEnum.UNLIKE, redisClient::unlikePost);
    }

    @Override
    public PageResult<PostResponse> getMyLikedPosts(Integer pageNum, Integer pageSize) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        // 从Redis获取用户点赞的帖子ID集合
        String setKey = CacheConstants.getUserLikePostsKey(userId);
        Set<Long> likedPostIds = redisClient.sget(setKey, Long.class);

        // 如果Redis为空，从数据库查询
        if (likedPostIds.isEmpty()) {
            likedPostIds = rebuildUserLikePostsSet(userId);
        }
        
        // 转换为List
        List<Long> postIdList = new ArrayList<>(likedPostIds);

        // 分页处理
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, postIdList.size());
        AssertUtil.isTrue(start < end && start < postIdList.size(), ResultCode.POST_MY_LIKE_ERROR);

        // 获取分页结果
        List<Long> pagedPostIds = postIdList.subList(start, end);
        
        // 批量查询帖子
        List<PostEntity> postEntities = postDao.listByIds(pagedPostIds);
        
        // 转换为VO
        List<PostResponse> voList = convertToResponse(postEntities);
        
        // 返回分页结果
        return new PageResult<>(voList, (long) postIdList.size(), (long) pageNum, (long) pageSize);
    }

    @Override
    public PageResult<PostResponse> getMyPublishedPosts(Integer pageNum, Integer pageSize) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        // 记录日志
        log.info("查询用户发布的帖子列表：userId={}, pageNum={}, pageSize={}", userId, pageNum, pageSize);
        
        // 分页查询用户发布的帖子
        Page<PostEntity> page = new Page<>(pageNum, pageSize);
        Page<PostEntity> resultPage = postDao.pageUserPublishedPosts(page, userId);
        
        // 获取帖子列表
        List<PostEntity> postEntities = resultPage.getRecords();
        
        // 转换为VO
        List<PostResponse> voList = convertToResponse(postEntities);
        
        // 返回分页结果
        return new PageResult<>(voList, resultPage.getTotal(), resultPage.getCurrent(), resultPage.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sharePost(Long postId) {
        // TODO
    }

    // ================================ 私有方法 ================================

    /**
     * 点赞操作执行器
     * @param postId 帖子ID
     * @param action  操作
     * @param executor 执行器
     */
    private void likeAction(Long postId, PostActionEnum action, BiFunction<Long, Long, Integer> executor) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 验证帖子是否存在
        AssertUtil.isTrue(postDetailCachePenetrationBloomFilter.contains(postId), ResultCode.POST_NOT_FOUND);

        // 执行点赞/取消点赞操作
        Integer result = executor.apply(postId, userId);

        // 判断操作结果
        ResultCode resultCode = action == PostActionEnum.LIKE ? ResultCode.POST_LIKE_ERROR : ResultCode.POST_NOT_LIKED;
        AssertUtil.isTrue(result == 1, resultCode);

        // 发送取消点赞消息到 Kafka
        postKafkaProducer.sendLikeMessage(postId, userId, action);

        // 记录日志
        log.info("{}成功：userId={}, postId={}", action.getDescription(), userId, postId);
    }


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
        return post.setUserId(userId)
                .setContent(plainText)
                .setImageCount(imageCount)
                .setVideoCount(videoCount);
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
     * 批量检查帖子是否已点赞
     */
    private Map<Long, Boolean> checkIsLikedBatch(List<Long> postIds, Long userId) {
        if (userId == null) {
            return postIds.stream().collect(Collectors.toMap(id -> id, id -> false));
        }
        // 通过用户喜欢帖子set列表检查
        String userLikePostsKey = CacheConstants.getUserLikePostsKey(userId);
        Set<Long> likedPostIds = redisClient.sget(userLikePostsKey, Long.class);
        // 缓存未命中，重建缓存
        if (ObjectUtils.isEmpty(likedPostIds)) {
            likedPostIds = rebuildUserLikePostsSet(userId);
        }
        return postIds.stream().collect(Collectors.toMap(id -> id, likedPostIds::contains));
    }

    /**
     * 检查当前用户是否已点赞
     */
    private Boolean checkIsLiked(Long postId, Long userId) {
        if (userId == null) {
            return false;
        }
        // 检查bitMap是否存在
        String bitmapKey = CacheConstants.getPostLikeBitmapKey(postId);
        Boolean hasKey = redisClient.hasKey(bitmapKey);

        // bitmap 存在
        if (hasKey) {
            // 从Redis Bitmap检查点赞状态
            return redisClient.isInBitMap(bitmapKey, userId);
        }
        // bitmap 不存在：从数据库重建
        boolean existsInDb = postLikeDao.existsByPostIdAndUserId(postId, userId);
        // 异步构建位图
        cacheAsyncHelper.execute(() -> rebuildBitmapByDb(postId));
        // 返回结果
        return existsInDb;
    }

    // ================================ 从DB重建缓存方法 =========================================

    /**
     * 从数据库重建用户喜欢帖子的set集合
     */
    public Set<Long> rebuildUserLikePostsSet(Long userId) {
        String userLikePostsKey = CacheConstants.getUserLikePostsKey(userId);
        List<Long> postIdsByUserId = postLikeDao.listPostIdsByUserId(userId);
        redisClient.sset(userLikePostsKey, postIdsByUserId, CacheConstants.ExpireTime.USER_LIKE_POSTS_EXPIRE);
        return Set.copyOf(postIdsByUserId);
    }


    /**
     * 从数据库重建帖子的喜欢用户位图
     */
    public void rebuildBitmapByDb(Long postId) {
        // 获取帖子的所有点赞用户ID列表
        List<Long> userIdList = postLikeDao.listUserIdsByPostId(postId);
        // 构建缓存Key
        String bitmapKey = CacheConstants.getPostLikeBitmapKey(postId);
        // 批量设置位
        redisClient.setBits(bitmapKey, userIdList, true);
        // 设置过期时间
        redisClient.expire(bitmapKey, CacheConstants.ExpireTime.POST_LIKE_BITMAP_EXPIRE);
    }

    /**
     * 从数据库获取帖子详情并缓存
     */
    private PostDetailResponse rebuildPostDetailFromDb(String cacheKey, Long postId) {
        // 从数据库查询
        PostEntity post = postDao.getById(postId);
        // 判空断言
        AssertUtil.notNull(post, ResultCode.POST_NOT_FOUND);
        // 拷贝属性
        PostDetailResponse detail = BeanUtil.copyProperties(post, PostDetailResponse.class);
        detail.setPostId(postId);
        // 存入缓存
        redisClient.set(cacheKey, detail, CacheConstants.ExpireTime.POST_EXPIRE);
        // 返回
        return detail;
    }

    // ================================ 实体转换方法 =========================================

    /**
     * 帖子数据库实体批量转换为帖子响应
     */
    private List<PostResponse> convertToResponse(List<PostEntity> postEntities) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 批量检查是否已点赞
        List<Long> postIds = postEntities.stream().map(PostEntity::getId).toList();
        Map<Long, Boolean> longBooleanMap = checkIsLikedBatch(postIds, userId);

        // 填充内容预览
        return postEntities.stream()
                .filter(Objects::nonNull)
                .map(post -> {
                    PostResponse postResponse = BeanUtil.copyProperties(post, PostResponse.class);
                    return postResponse.setPostId(post.getId())
                            .setIsLiked(longBooleanMap.get(post.getId()))
                            .setContentPreview(FindUtils.truncate(post.getContent(), 100));
                }).toList();
    }
    
    @Override
    public List<PostReviewEntity> getReviewOpinions(Long postId) {
        log.info("查询帖子审核意见：postId={}", postId);
        
        // 校验帖子是否存在
        PostEntity post = postDao.getById(postId);
        AssertUtil.notNull(post, ResultCode.POST_NOT_FOUND);
        
        // 查询审核记录列表（按时间升序）
        List<PostReviewEntity> reviews = 
                postReviewDao.listByPostId(postId);
        
        log.info("查询帖子审核意见完成：postId={}, 审核记录数={}", postId, reviews.size());
        
        return reviews;
    }
}

