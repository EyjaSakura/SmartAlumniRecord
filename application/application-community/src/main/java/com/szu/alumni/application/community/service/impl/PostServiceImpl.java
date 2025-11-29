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
import com.szu.alumni.component.common.entity.post.PostLikeEntity;
import com.szu.alumni.component.common.enums.ContentBlockTypeEnum;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.common.utils.FindUtils;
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

import java.util.*;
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
                    postResponse.setContentPreview(FindUtils.truncate(post.getContent(), 100));
                    postResponse.setIsLiked(checkIsLiked(post.getId(), userId)).setPostId(post.getId());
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
            // 缓存命中：异步增加浏览次数（Redis + MySQL）
            cacheAsyncHelper.execute(() -> {
                redisClient.incrementPostViewCount(postId);
                postDao.increaseViewCount(postId);
            });
        } else {
            // 缓存未命中
            cachedDetail = redissonLockTemplate.tryExecuteWithLock(
                    CacheConstants.getPostDetailLockCacheKey(postId),
                    500L,
                    () -> getPostDetailFromDb(postId),
                    () -> redisClient.get(cacheKey, PostDetailResponse.class)
            );
            
            // 首次访问，增加浏览量
            if (cachedDetail != null) {
                cacheAsyncHelper.execute(() -> {
                    redisClient.incrementPostViewCount(postId);
                    postDao.increaseViewCount(postId);
                });
            }
        }
        
        // 填充点赞信息、操作权限信息
        enrichPostDetail(cachedDetail);
        
        // 从Redis获取实时浏览量和点赞数
        if (cachedDetail != null) {
            Long viewCount = redisClient.getPostViewCount(postId);
            Long likeCount = redisClient.getPostLikeCount(postId);
            
            // 如果Redis中有数据，优先使用Redis的数据（更实时）
            if (viewCount > 0) {
                cachedDetail.setViewCount(viewCount.intValue());
            }
            if (likeCount > 0) {
                cachedDetail.setLikeCount(likeCount.intValue());
            }
        }
        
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

        PostEntity postEntity = buildPostEntity(request, userId);
        postEntity.setId(postId);

        // 保存到数据库
        boolean updated = postDao.updateById(postEntity);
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
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        // 验证帖子是否存在
        AssertUtil.isTrue(postDetailCachePenetrationBloomFilter.contains(postId), ResultCode.POST_NOT_FOUND);
        
        // 使用Lua脚本原子性执行点赞操作
        Integer result = redisClient.likePost(postId, userId);
        
        // 判断操作结果
        if (result == 0) {
            // 已经点赞过
            AssertUtil.isTrue(false, ResultCode.POST_ALREADY_LIKED);
        } else if (result == -1) {
            // 参数错误或执行失败
            AssertUtil.isTrue(false, ResultCode.POST_LIKE_ERROR);
        }
        
        // 异步持久化到MySQL
        cacheAsyncHelper.execute(() -> {
            try {
                // 保存点赞记录到数据库
                PostLikeEntity likeEntity =
                    new PostLikeEntity();
                likeEntity.setPostId(postId);
                likeEntity.setUserId(userId);
                postLikeDao.save(likeEntity);
                
                // 更新帖子点赞数
                postDao.increaseLikeCount(postId);
                
                log.info("点赞持久化成功：userId={}, postId={}", userId, postId);
            } catch (Exception e) {
                log.error("点赞持久化失败：userId={}, postId={}", userId, postId, e);
                // 持久化失败，回滚Redis操作
                redisClient.unlikePost(postId, userId);
            }
        });
        
        // 清除帖子详情缓存
        redisClient.delete(CacheConstants.getPostDetailCacheKey(postId));
        
        // 记录日志
        log.info("点赞成功：userId={}, postId={}", userId, postId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlikePost(Long postId) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        // 验证帖子是否存在
        AssertUtil.isTrue(postDetailCachePenetrationBloomFilter.contains(postId), ResultCode.POST_NOT_FOUND);
        
        // 使用Lua脚本原子性执行取消点赞操作（Redis）
        Integer result = redisClient.unlikePost(postId, userId);
        
        // 判断操作结果
        if (result == 0) {
            // 未点赞过
            AssertUtil.isTrue(false, ResultCode.POST_NOT_LIKED);
        } else if (result == -1) {
            // 参数错误或执行失败
            AssertUtil.isTrue(false, ResultCode.POST_UNLIKE_ERROR);
        }
        
        // 异步持久化到MySQL
        cacheAsyncHelper.execute(() -> {
            try {
                // 删除点赞记录
                postLikeDao.deleteByPostIdAndUserId(postId, userId);
                
                // 更新帖子点赞数
                postDao.decreaseLikeCount(postId);
                
                log.info("取消点赞持久化成功：userId={}, postId={}", userId, postId);
            } catch (Exception e) {
                log.error("取消点赞持久化失败：userId={}, postId={}", userId, postId, e);
                // 持久化失败，回滚Redis操作
                redisClient.likePost(postId, userId);
            }
        });
        
        // 清除帖子详情缓存
        redisClient.delete(CacheConstants.getPostDetailCacheKey(postId));
        
        // 记录日志
        log.info("取消点赞成功：userId={}, postId={}", userId, postId);
    }

    @Override
    public PageResult<PostResponse> getMyLikedPosts(Integer pageNum, Integer pageSize) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        // 从Redis获取用户点赞的帖子ID集合
        Set<Long> likedPostIds = redisClient.getUserLikedPostIds(userId);
        
        // 如果Redis为空，从数据库查询
        if (likedPostIds.isEmpty()) {
            List<Long> postIdsFromDb = postLikeDao.listPostIdsByUserId(userId);
            if (postIdsFromDb == null || postIdsFromDb.isEmpty()) {
                return new PageResult<>(List.of(), 0L, (long) pageNum, (long) pageSize);
            }
            likedPostIds = new HashSet<>(postIdsFromDb);
            
            // 异步同步到Redis
            if (!likedPostIds.isEmpty()) {
                Long finalUserId = userId;
                Set<Long> finalLikedPostIds = likedPostIds;
                cacheAsyncHelper.execute(() -> {
                    redisClient.setUserLikedPostIds(finalUserId, finalLikedPostIds);
                });
            }
        }
        
        // 转换为List并排序
        List<Long> postIdList = new ArrayList<>(likedPostIds);
        postIdList.sort(Collections.reverseOrder()); // 降序排序
        
        // 分页处理
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, postIdList.size());
        
        if (start >= postIdList.size()) {
            return new PageResult<>(List.of(), (long) postIdList.size(), (long) pageNum, (long) pageSize);
        }
        
        List<Long> pagedPostIds = postIdList.subList(start, end);
        
        // 批量查询帖子
        List<PostEntity> posts = postDao.listByIds(pagedPostIds);
        
        // 转换为VO
        List<PostResponse> voList = posts.stream()
                .map(post -> {
                    PostResponse postResponse = BeanUtil.copyProperties(post, PostResponse.class);
                    postResponse.setContentPreview(FindUtils.truncate(post.getContent(), 100));
                    postResponse.setIsLiked(true) // 已经是点赞列表，肯定是点赞过的
                              .setPostId(post.getId());
                    return postResponse;
                })
                .toList();
        
        // 返回分页结果
        return new PageResult<>(voList, (long) postIdList.size(), (long) pageNum, (long) pageSize);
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
        detail.setPostId(postId);
        // 存入缓存
        redisClient.set(cacheKey, detail, CacheConstants.ExpireTime.POST_EXPIRE);
        // 返回
        return detail;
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
        if (userId == null) {
            return false;
        }
        
        // 优先从Redis Bitmap检查点赞状态（性能最优）
        Boolean isLiked = redisClient.isPostLiked(postId, userId);
        
        // 如果Redis中没有数据，从数据库查询
        if (Boolean.FALSE.equals(isLiked)) {
            // 验证数据库中是否真的没有点赞（防止Redis缓存失效）
            boolean existsInDb = postLikeDao.existsByPostIdAndUserId(postId, userId);
            
            // 如果数据库中有，同步到Redis
            if (existsInDb) {
                cacheAsyncHelper.execute(() -> {
                    redisClient.setBit(CacheConstants.getPostLikeBitmapKey(postId), userId, true);
                    redisClient.setPostLikeBitmapExpire(postId, CacheConstants.ExpireTime.POST_LIKE_BITMAP_EXPIRE);
                });
                return true;
            }
        }

        return isLiked;
    }
}

