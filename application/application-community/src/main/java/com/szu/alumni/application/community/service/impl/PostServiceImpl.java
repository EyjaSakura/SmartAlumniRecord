package com.szu.alumni.application.community.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.community.converter.PostConverter;
import com.szu.alumni.component.common.dto.post.request.PostPublishRequest;
import com.szu.alumni.component.common.dto.post.request.PostQueryRequest;
import com.szu.alumni.component.common.dto.post.request.PostUpdateRequest;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.post.response.PostDetailResponse;
import com.szu.alumni.component.common.dto.post.response.PostResponse;
import com.szu.alumni.application.community.service.PostService;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.entity.post.ContentBlock;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.entity.post.PostLikeEntity;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.post.PostLikeDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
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

    // ===== 缓存Key常量 =====
    private static final String CACHE_POST_DETAIL = "post:detail:";
    private static final String CACHE_POST_LIST = "post:list:";
    private static final String CACHE_POST_LIKE = "post:like:";
    private static final long CACHE_POST_DETAIL_TTL = 600; // 10分钟
    private static final long CACHE_POST_LIST_TTL = 300; // 5分钟
    private static final long CACHE_POST_LIKE_TTL = 600; // 10分钟

    private final PostDao postDao;
    private final PostLikeDao postLikeDao;
    private final PostConverter postConverter;
    private final RedisClient redisClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publishPost(PostPublishRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        
        // 记录日志
        log.info("用户 {} 发布帖子：title={}", userId, request.getTitle());
        
        // 校验内容块
        validateContentBlocks(request.getContentBlocks());
        
        // 提取纯文本内容（用于搜索和摘要）
        String plainText = extractPlainText(request.getContentBlocks());
        
        // 统计图片和视频数量
        int imageCount = (int) request.getContentBlocks().stream()
                .filter(block -> "image".equals(block.getType()))
                .count();
        int videoCount = (int) request.getContentBlocks().stream()
                .filter(block -> "video".equals(block.getType()))
                .count();
        
        // 构建帖子实体
        PostEntity post = PostEntity.builder()
                .userId(userId)
                .classId(request.getClassId())
                .title(request.getTitle())
                .content(plainText)
                .contentBlocks(request.getContentBlocks())
                .location(request.getLocation())
                .longitude(request.getLongitude())
                .latitude(request.getLatitude())
                .postType(request.getPostType() != null ? request.getPostType() : 1)
                .isTop(0)
                .viewCount(0)
                .likeCount(0)
                .commentCount(0)
                .shareCount(0)
                .imageCount(imageCount)
                .videoCount(videoCount)
                .status(PostStatusEnum.NORMAL.getValue())
                .build();
        
        // 保存到数据库
        boolean saved = postDao.save(post);
        if (!saved) {
            throw new RuntimeException("发布帖子失败");
        }
        
        // 清除帖子列表缓存（异步执行，不阻塞主流程）
        clearPostListCacheAsync();
        
        // 记录成功日志
        log.info("帖子发布成功：postId={}", post.getId());
        
        return post.getId();
    }

    @Override
    public PageResult<PostResponse> getPostList(PostQueryRequest request) {
        // 记录日志
        log.debug("查询帖子列表：pageNum={}, pageSize={}, sortBy={}", 
                request.getPageNum(), request.getPageSize(), request.getSortBy());
        
        // 构建缓存Key
        String cacheKey = buildPostListCacheKey(request);
        
        // 尝试从缓存获取（使用TypeReference避免类型擦除问题）
        com.fasterxml.jackson.core.type.TypeReference<PageResult<PostResponse>> typeRef =
                new com.fasterxml.jackson.core.type.TypeReference<PageResult<PostResponse>>() {};
        PageResult<PostResponse> cachedResult = redisClient.get(cacheKey, typeRef);
        if (cachedResult != null && cachedResult.getRecords() != null) {
            log.debug("从缓存中获取帖子列表：cacheKey={}", cacheKey);
            // 填充用户信息和点赞状态（缓存中不存储这些动态信息）
            enrichPostList(cachedResult.getRecords());
            return cachedResult;
        }
        
        // 构建查询条件
        LambdaQueryWrapper<PostEntity> queryWrapper = buildPostQueryWrapper(request);
        
        // 分页查询
        Page<PostEntity> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<PostEntity> resultPage = postDao.pagePosts(page, queryWrapper);
        
        // 转换为VO
        List<PostResponse> voList = postConverter.toVOList(resultPage.getRecords());
        
        // 填充用户信息、班级信息、点赞状态等
        enrichPostList(voList);
        
        // 构建分页结果（使用 common 中的 PageResult 构造函数）
        PageResult<PostResponse> result = new PageResult<>(
                voList,
                resultPage.getTotal(),
                resultPage.getCurrent(),
                resultPage.getSize()
        );
        
        // 存入缓存（异步执行，不阻塞主流程）
        redisClient.set(cacheKey, result, CACHE_POST_LIST_TTL);
        
        return result;
    }

    @Override
    public PostDetailResponse getPostDetail(Long postId) {
        // 构建缓存Key
        String cacheKey = CACHE_POST_DETAIL + postId;
        
        // 尝试从缓存获取
        PostDetailResponse cachedDetail = redisClient.get(cacheKey, PostDetailResponse.class);
        if (cachedDetail != null) {
            log.debug("从缓存中获取帖子详情：postId={}", postId);
            // 填充当前用户相关信息（点赞状态、权限等）
            enrichPostDetail(cachedDetail);
            // 异步增加浏览次数（不阻塞主流程）
            increaseViewCountAsync(postId);
            return cachedDetail;
        }
        
        // 从数据库查询
        PostEntity post = postDao.getById(postId);
        if (post == null || PostStatusEnum.isDeleted(post.getStatus())) {
            throw new RuntimeException("帖子不存在或已被删除");
        }
        if (PostStatusEnum.BLOCKED.getValue().equals(post.getStatus())) {
            throw new RuntimeException("该帖子已被屏蔽");
        }
        
        // 转换为VO
        PostDetailResponse detail = postConverter.toDetailVO(post);
        
        // 填充用户信息、班级信息等
        enrichPostDetail(detail);
        
        // 存入缓存（异步执行）
        redisClient.set(cacheKey, detail, CACHE_POST_DETAIL_TTL);
        
        // 异步增加浏览次数
        increaseViewCountAsync(postId);
        
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePost(Long postId, PostUpdateRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        
        // 查询帖子
        PostEntity post = postDao.getById(postId);
        if (post == null || PostStatusEnum.isDeleted(post.getStatus())) {
            throw new RuntimeException("帖子不存在或已被删除");
        }
        
        // 权限校验：只能编辑自己的帖子
        if (!Objects.equals(post.getUserId(), userId)) {
            throw new RuntimeException("只能编辑自己的帖子");
        }
        
        // 校验内容块
        validateContentBlocks(request.getContentBlocks());
        
        // 提取纯文本内容
        String plainText = extractPlainText(request.getContentBlocks());
        
        // 统计图片和视频数量
        int imageCount = (int) request.getContentBlocks().stream()
                .filter(block -> "image".equals(block.getType()))
                .count();
        int videoCount = (int) request.getContentBlocks().stream()
                .filter(block -> "video".equals(block.getType()))
                .count();
        
        // 更新帖子
        post.setTitle(request.getTitle());
        post.setContent(plainText);
        post.setContentBlocks(request.getContentBlocks());
        post.setLocation(request.getLocation());
        post.setLongitude(request.getLongitude());
        post.setLatitude(request.getLatitude());
        post.setImageCount(imageCount);
        post.setVideoCount(videoCount);
        
        // 保存到数据库
        boolean updated = postDao.updateById(post);
        if (!updated) {
            throw new RuntimeException("更新帖子失败");
        }
        
        // 清除缓存（缓存双删策略）
        clearPostCache(postId);
        clearPostListCacheAsync();
        
        // 延迟删除缓存（防止缓存不一致）
        CompletableFuture.runAsync(() -> {
            try {
                Thread.sleep(500);
                clearPostCache(postId);
            } catch (InterruptedException e) {
                log.error("延迟删除缓存异常", e);
            }
        });
        
        // 记录日志
        log.info("帖子更新成功：postId={}", postId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePost(Long postId) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            throw new RuntimeException("用户未登录");
        }
        
        // 查询帖子
        PostEntity post = postDao.getById(postId);
        if (post == null || PostStatusEnum.isDeleted(post.getStatus())) {
            throw new RuntimeException("帖子不存在或已被删除");
        }
        
        // 权限校验：只能删除自己的帖子（管理员可删除任何帖子）
        if (!Objects.equals(post.getUserId(), userId)) {
            // TODO: 检查是否为管理员
            throw new RuntimeException("只能删除自己的帖子");
        }
        
        // 软删除（修改status为0）
        post.setStatus(PostStatusEnum.DELETED.getValue());
        boolean deleted = postDao.updateById(post);
        if (!deleted) {
            throw new RuntimeException("删除帖子失败");
        }
        
        // 清除缓存
        clearPostCache(postId);
        clearPostListCacheAsync();
        
        // 记录日志
        log.info("帖子删除成功：postId={}", postId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void topPost(Long postId) {
        // TODO: 权限校验：需要班级档长或管理员权限
        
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
        log.info("帖子置顶成功：postId={}", postId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void untopPost(Long postId) {
        // TODO: 权限校验
        
        // 查询帖子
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
        log.info("取消置顶成功：postId={}", postId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likePost(Long postId) {
        // 获取当前用户ID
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
        log.info("点赞成功：userId={}, postId={}", userId, postId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlikePost(Long postId) {
        // 获取当前用户ID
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
        log.info("取消点赞成功：userId={}, postId={}", userId, postId);
    }

    @Override
    public PageResult<PostResponse> getMyLikedPosts(Integer pageNum, Integer pageSize) {
        // 获取当前用户ID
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
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sharePost(Long postId) {
        // 查询帖子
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
        log.info("分享成功：postId={}", postId);
    }

    // ========== 私有方法 ==========

    /**
     * 校验内容块
     */
    private void validateContentBlocks(List<ContentBlock> contentBlocks) {
        if (contentBlocks == null || contentBlocks.isEmpty()) {
            throw new RuntimeException("内容块不能为空");
        }
        
        if (contentBlocks.size() > 20) {
            throw new RuntimeException("内容块数量不能超过20个");
        }
        
        // 统计图片和视频数量
        long imageCount = contentBlocks.stream()
                .filter(block -> "image".equals(block.getType()))
                .count();
        long videoCount = contentBlocks.stream()
                .filter(block -> "video".equals(block.getType()))
                .count();
        
        if (imageCount > 9) {
            throw new RuntimeException("图片数量不能超过9张");
        }
        if (videoCount > 3) {
            throw new RuntimeException("视频数量不能超过3个");
        }
        
        // 校验每个内容块
        for (int i = 0; i < contentBlocks.size(); i++) {
            ContentBlock block = contentBlocks.get(i);
            if (StrUtil.isBlank(block.getType())) {
                throw new RuntimeException("内容块类型不能为空");
            }
            if (block.getOrder() == null || block.getOrder() != i + 1) {
                throw new RuntimeException("内容块排序必须从1开始连续递增");
            }
            
            switch (block.getType()) {
                case "text":
                    if (StrUtil.isBlank(block.getContent())) {
                        throw new RuntimeException("文本内容不能为空");
                    }
                    if (block.getContent().length() > 5000) {
                        throw new RuntimeException("文本内容不能超过5000字符");
                    }
                    break;
                case "image":
                case "video":
                    if (StrUtil.isBlank(block.getUrl())) {
                        throw new RuntimeException("资源URL不能为空");
                    }
                    break;
                default:
                    throw new RuntimeException("不支持的内容块类型：" + block.getType());
            }
        }
    }

    /**
     * 提取纯文本内容（用于搜索和摘要）
     */
    private String extractPlainText(List<ContentBlock> contentBlocks) {
        return contentBlocks.stream()
                .filter(block -> "text".equals(block.getType()))
                .map(ContentBlock::getContent)
                .collect(Collectors.joining("\n"));
    }

    /**
     * 构建帖子查询条件
     */
    private LambdaQueryWrapper<PostEntity> buildPostQueryWrapper(PostQueryRequest request) {
        LambdaQueryWrapper<PostEntity> queryWrapper = new LambdaQueryWrapper<>();
        
        // 状态：正常
        queryWrapper.eq(PostEntity::getStatus, PostStatusEnum.NORMAL.getValue());
        
        // 班级筛选
        if (request.getClassId() != null) {
            queryWrapper.eq(PostEntity::getClassId, request.getClassId());
        }
        
        // 用户筛选
        if (request.getUserId() != null) {
            queryWrapper.eq(PostEntity::getUserId, request.getUserId());
        }
        
        // 帖子类型筛选
        if (request.getPostType() != null) {
            queryWrapper.eq(PostEntity::getPostType, request.getPostType());
        }
        
        // 关键词搜索（标题+内容）
        if (StrUtil.isNotBlank(request.getKeyword())) {
            queryWrapper.and(wrapper -> wrapper
                    .like(PostEntity::getTitle, request.getKeyword())
                    .or()
                    .like(PostEntity::getContent, request.getKeyword())
            );
        }
        
        // 只看有图片的
        if (Boolean.TRUE.equals(request.getHasImage())) {
            queryWrapper.gt(PostEntity::getImageCount, 0);
        }
        
        // 只看有视频的
        if (Boolean.TRUE.equals(request.getHasVideo())) {
            queryWrapper.gt(PostEntity::getVideoCount, 0);
        }
        
        // 排序
        String sortBy = request.getSortBy() != null ? request.getSortBy() : "time";
        switch (sortBy) {
            case "hot":
                // 热度排序：综合点赞数、评论数、分享数
                queryWrapper.orderByDesc(post -> 
                        post.getLikeCount() * 2 + post.getCommentCount() * 3 + post.getShareCount() * 5
                );
                break;
            case "follow":
                // TODO: 关注排序（需要关联用户关注表）
                queryWrapper.orderByDesc(PostEntity::getCreateTime);
                break;
            case "time":
            default:
                // 时间排序（置顶帖子优先）
                queryWrapper.orderByDesc(PostEntity::getIsTop);
                queryWrapper.orderByDesc(PostEntity::getCreateTime);
                break;
        }
        
        return queryWrapper;
    }

    /**
     * 构建帖子列表缓存Key
     */
    private String buildPostListCacheKey(PostQueryRequest request) {
        return CACHE_POST_LIST + 
                request.getSortBy() + ":" +
                (request.getClassId() != null ? request.getClassId() : "null") + ":" +
                (request.getUserId() != null ? request.getUserId() : "null") + ":" +
                (request.getPostType() != null ? request.getPostType() : "null") + ":" +
                request.getPageNum();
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
        // TODO: 查询用户信息
        // TODO: 查询班级信息
        
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        
        // 填充点赞状态
        if (userId != null && detail.getPostId() != null) {
            detail.setIsLiked(checkIsLiked(detail.getPostId(), userId));
        } else {
            detail.setIsLiked(false);
        }
        
        // 填充权限信息
        detail.setIsAuthor(Objects.equals(detail.getUserId(), userId));
        detail.setCanEdit(Objects.equals(detail.getUserId(), userId));
        detail.setCanDelete(Objects.equals(detail.getUserId(), userId));
    }

    /**
     * 检查当前用户是否已点赞
     */
    private Boolean checkIsLiked(Long postId, Long userId) {
        // 从Redis检查点赞状态
        String cacheKey = CACHE_POST_LIKE + postId + ":" + userId;
        Boolean cached = redisClient.get(cacheKey, Boolean.class);
        if (cached != null) {
            return cached;
        }
        
        // 从数据库查询
        boolean isLiked = postLikeDao.existsByPostIdAndUserId(postId, userId);
        
        // 存入缓存
        redisClient.set(cacheKey, isLiked, CACHE_POST_LIKE_TTL);
        
        return isLiked;
    }

    /**
     * 增加浏览次数（异步）
     */
    private void increaseViewCountAsync(Long postId) {
        CompletableFuture.runAsync(() -> {
            try {
                postDao.increaseViewCount(postId);
            } catch (Exception e) {
                log.error("异步增加浏览次数失败：postId={}", postId, e);
            }
        });
    }

    /**
     * 清除帖子缓存
     */
    private void clearPostCache(Long postId) {
        String cacheKey = CACHE_POST_DETAIL + postId;
        redisClient.delete(cacheKey);
    }

    /**
     * 异步清除帖子列表缓存
     */
    private void clearPostListCacheAsync() {
        CompletableFuture.runAsync(() -> {
            try {
                // 清除所有帖子列表缓存（使用前缀删除）
                redisClient.deleteByPrefix(CACHE_POST_LIST);
            } catch (Exception e) {
                log.error("清除帖子列表缓存失败", e);
            }
        });
    }
}

