package com.szu.alumni.application.community.strategy.post.impl;

import cn.hutool.core.bean.BeanUtil;
import com.szu.alumni.application.community.strategy.post.PostExecutor;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.template.RedissonLockTemplate;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.post.response.PostDetailResponse;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.enums.PostHeadEnum;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.post.PostLikeDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 热帖执行器
 * 热帖使用Redis缓存，提供高性能读写
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class HotPostExecutor implements PostExecutor {

    private final PostDao postDao;
    private final PostLikeDao postLikeDao;
    private final RedisClient redisClient;
    private final RedissonLockTemplate redissonLockTemplate;

    @Override
    public PostHeadEnum getPostHead() {
        return PostHeadEnum.HOT_POST;
    }

    @Override
    public PostDetailResponse getPostDetail(Long postId) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();

        // 构建缓存Key
        String cacheKey = CacheConstants.getPostDetailCacheKey(postId);
        String viewKey = CacheConstants.getPostViewCountKey(postId);
        String likeKey = CacheConstants.getPostLikeCountKey(postId);

        // 尝试从缓存获取
        PostDetailResponse cachedDetail = redisClient.get(cacheKey, PostDetailResponse.class);
        
        // 缓存未命中，从数据库获取并缓存
        if (cachedDetail == null) {
            cachedDetail = redissonLockTemplate.tryExecuteWithLock(
                    CacheConstants.getPostDetailLockCacheKey(postId),
                    500L,
                    () -> rebuildPostDetailFromDb(cacheKey, postId),
                    () -> redisClient.get(cacheKey, PostDetailResponse.class)
            );
        }

        // 获取浏览量（从Redis）
        Long viewCount = redisClient.increment(viewKey, CacheConstants.ExpireTime.POST_VIEW_COUNT_EXPIRE);
        
        // 获取点赞数（从Redis）
        Integer likeCount = redisClient.get(likeKey, Integer.class);
        
        // 判断是否已点赞（从Redis Bitmap）
        Boolean isLiked = false;
        if (userId != null) {
            String bitmapKey = CacheConstants.getPostLikeBitmapKey(postId);
            isLiked = redisClient.getBit(bitmapKey, userId);
        }

        // 填充数据
        cachedDetail.setViewCount(viewCount != null ? viewCount : cachedDetail.getViewCount())
                .setLikeCount(likeCount != null ? likeCount : cachedDetail.getLikeCount())
                .setIsLiked(Boolean.TRUE.equals(isLiked));

        log.debug("热帖详情查询成功：postId={}, viewCount={}, likeCount={}", postId, viewCount, likeCount);
        
        return cachedDetail;
    }

    @Override
    public void likePost(Long postId, Long userId) {
        // 执行Redis Lua脚本进行点赞（原子性操作）
        Integer result = redisClient.likePost(postId, userId);
        
        // 判断操作结果
        AssertUtil.isTrue(result == 1, ResultCode.POST_LIKE_ERROR);
        
        // 记录日志
        log.info("热帖点赞成功：postId={}, userId={}", postId, userId);
    }

    @Override
    public void unlikePost(Long postId, Long userId) {
        // 执行Redis Lua脚本取消点赞（原子性操作）
        Integer result = redisClient.unlikePost(postId, userId);
        
        // 判断操作结果
        AssertUtil.isTrue(result == 1, ResultCode.POST_UNLIKE_ERROR);
        
        // 记录日志
        log.info("热帖取消点赞成功：postId={}, userId={}", postId, userId);
    }

    @Override
    public void increaseViewCount(Long postId) {
        // 增加Redis中的浏览量
        String viewKey = CacheConstants.getPostViewCountKey(postId);
        redisClient.increment(viewKey, CacheConstants.ExpireTime.POST_VIEW_COUNT_EXPIRE);
        
        log.debug("热帖浏览量+1：postId={}", postId);
    }

    /**
     * 从数据库重建帖子详情缓存
     * 
     * @param cacheKey 缓存Key
     * @param postId 帖子ID
     * @return 帖子详情
     */
    private PostDetailResponse rebuildPostDetailFromDb(String cacheKey, Long postId) {
        // 从数据库查询
        PostEntity post = postDao.getById(postId);
        AssertUtil.notNull(post, ResultCode.POST_NOT_FOUND);
        
        // 转换为响应对象
        PostDetailResponse detail = BeanUtil.copyProperties(post, PostDetailResponse.class);
        detail.setPostId(postId);
        
        // 存入缓存
        redisClient.set(cacheKey, detail, CacheConstants.ExpireTime.POST_EXPIRE);
        
        log.debug("从数据库重建热帖缓存：postId={}", postId);
        
        return detail;
    }
}
