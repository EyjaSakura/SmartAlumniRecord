package com.szu.alumni.application.community.service.recommend;

import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.recommend.PostCandidate;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.post.response.PostResponse;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.entity.recommend.RecommendCacheEntity;
import com.szu.alumni.component.repository.dao.recommend.RecommendCacheDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 推荐服务编排层
 * 整合召回、精排、缓存等功能，提供完整的推荐服务
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final RecallService recallService;
    private final RankingService rankingService;
    private final UserProfileService userProfileService;
    private final RecommendCacheDao recommendCacheDao;
    private final RedisClient redisClient;
    
    // 召回倍数（召回数量 = 返回数量 * 倍数）
    private static final int RECALL_MULTIPLIER = 50;

    /**
     * 推荐帖子（主入口）
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 推荐帖子分页结果
     */
    public PageResult<PostResponse> recommendPosts(Integer pageNum, Integer pageSize) {
        // 从UserContextHolder获取当前登录用户ID
        Long userId = UserContextHolder.getUserId();
        
        if (userId == null) {
            log.warn("用户未登录，返回空推荐");
            return PageResult.empty();
        }

        log.info("推荐帖子请求: userId={}, pageNum={}, pageSize={}", userId, pageNum, pageSize);
        long startTime = System.currentTimeMillis();

        try {
            // 1. 检查缓存
            List<Long> cachedPostIds = getCachedRecommendations(userId);
            
            if (cachedPostIds != null && !cachedPostIds.isEmpty()) {
                log.info("命中推荐缓存: userId={}, cacheSize={}", userId, cachedPostIds.size());
                return buildPageResultFromCache(cachedPostIds, pageNum, pageSize);
            }

            // 2. 缓存未命中，执行召回和精排
            List<PostEntity> rankedPosts = executeRecommendation(userId, pageSize);

            // 3. 缓存推荐结果
            cacheRecommendations(userId, rankedPosts);

            // 4. 构建分页结果
            PageResult<PostResponse> result = buildPageResult(rankedPosts, pageNum, pageSize);

            long costTime = System.currentTimeMillis() - startTime;
            log.info("推荐完成: userId={}, resultCount={}, costTime={}ms", 
                userId, result.getRecords().size(), costTime);

            return result;

        } catch (Exception e) {
            log.error("推荐失败: userId={}", userId, e);
            return PageResult.empty();
        }
    }

    /**
     * 执行推荐（召回+精排）
     * 
     * @param userId 用户ID
     * @param pageSize 每页大小
     * @return 排序后的帖子列表
     */
    private List<PostEntity> executeRecommendation(Long userId, int pageSize) {
        // 1. 计算召回数量（召回50倍数据用于精排）
        int recallSize = pageSize * RECALL_MULTIPLIER;

        // 2. 多路召回
        List<PostCandidate> candidates = recallService.recallPosts(userId, recallSize);
        
        if (candidates.isEmpty()) {
            log.warn("召回无结果: userId={}", userId);
            return new ArrayList<>();
        }

        log.info("召回完成: userId={}, candidateCount={}", userId, candidates.size());

        // 3. 精排
        List<PostEntity> rankedPosts = rankingService.rankPosts(userId, candidates);
        
        log.info("精排完成: userId={}, rankedCount={}", userId, rankedPosts.size());

        return rankedPosts;
    }

    /**
     * 从缓存获取推荐结果
     * 
     * @param userId 用户ID
     * @return 帖子ID列表
     */
    private List<Long> getCachedRecommendations(Long userId) {
        try {
            // 使用CacheConstants生成缓存键
            String cacheKey = CacheConstants.getRecommendPostsKey(userId);
            
            // 调用RedisClient从Redis获取List数据（0到-1表示获取所有）
            List<Object> cached = redisClient.range(cacheKey, 0, -1);
            
            if (cached != null && !cached.isEmpty()) {
                return cached.stream()
                    .map(obj -> Long.valueOf(obj.toString()))
                    .collect(Collectors.toList());
            }

        } catch (Exception e) {
            log.error("获取推荐缓存失败: userId={}", userId, e);
        }
        
        return null;
    }

    /**
     * 缓存推荐结果
     * 
     * @param userId 用户ID
     * @param posts 帖子列表
     */
    private void cacheRecommendations(Long userId, List<PostEntity> posts) {
        if (posts == null || posts.isEmpty()) {
            return;
        }

        try {
            // 提取帖子ID
            List<Long> postIds = posts.stream()
                .map(PostEntity::getId)
                .collect(Collectors.toList());

            // 使用CacheConstants生成缓存键
            String cacheKey = CacheConstants.getRecommendPostsKey(userId);
            
            // 删除旧缓存
            redisClient.delete(cacheKey);
            
            // 将Long转换为Object列表
            List<Object> objectList = new ArrayList<>(postIds);
            
            // 缓存到Redis并设置过期时间（使用CacheConstants中定义的过期时间）
            redisClient.rightPushAll(cacheKey, objectList, CacheConstants.ExpireTime.RECOMMEND_POSTS_EXPIRE);

            // 同步到MySQL（用于数据分析）
            saveRecommendCacheToDb(userId, postIds);

            log.debug("缓存推荐结果: userId={}, count={}", userId, postIds.size());

        } catch (Exception e) {
            log.error("缓存推荐结果失败: userId={}", userId, e);
        }
    }

    /**
     * 保存推荐缓存到数据库
     * 
     * @param userId 用户ID
     * @param postIds 帖子ID列表
     */
    private void saveRecommendCacheToDb(Long userId, List<Long> postIds) {
        try {
            // 查询用户的推荐缓存记录
            RecommendCacheEntity cache = recommendCacheDao.lambdaQuery()
                .eq(RecommendCacheEntity::getUserId, userId)
                .eq(RecommendCacheEntity::getRecommendType, "POST")
                .one();

            // 计算过期时间（使用CacheConstants中定义的过期时间，转换为LocalDateTime）
            LocalDateTime expireTime = LocalDateTime.now()
                .plusSeconds(CacheConstants.ExpireTime.RECOMMEND_POSTS_EXPIRE);

            if (cache == null) {
                // 新增推荐缓存记录
                cache = RecommendCacheEntity.builder()
                    .userId(userId)
                    .recommendType("POST")
                    .itemIds(postIds)
                    .expireTime(expireTime)
                    .build();
                recommendCacheDao.save(cache);
            } else {
                // 更新已有的推荐缓存记录
                cache.setItemIds(postIds);
                cache.setExpireTime(expireTime);
                recommendCacheDao.updateById(cache);
            }

        } catch (Exception e) {
            log.error("保存推荐缓存到数据库失败: userId={}", userId, e);
        }
    }

    /**
     * 清除推荐缓存
     * 用户产生新行为时调用
     * 
     * @param userId 用户ID
     */
    public void clearRecommendCache(Long userId) {
        if (userId == null) {
            return;
        }

        try {
            // 使用CacheConstants生成缓存键
            String cacheKey = CacheConstants.getRecommendPostsKey(userId);
            
            // 调用RedisClient清除Redis缓存
            redisClient.delete(cacheKey);

            // 清除用户画像缓存（触发重新计算）
            // TODO: 集成Spring Cache后实现

            log.info("清除推荐缓存: userId={}", userId);

        } catch (Exception e) {
            log.error("清除推荐缓存失败: userId={}", userId, e);
        }
    }

    /**
     * 从缓存构建分页结果
     * 
     * @param postIds 缓存的帖子ID列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    private PageResult<PostResponse> buildPageResultFromCache(List<Long> postIds, 
                                                                int pageNum, int pageSize) {
        try {
            // 计算分页范围
            int start = (pageNum - 1) * pageSize;
            int end = Math.min(start + pageSize, postIds.size());

            if (start >= postIds.size()) {
                return PageResult.empty();
            }

            // 获取当前页的帖子ID
            List<Long> pagePostIds = postIds.subList(start, end);

            // TODO: 批量查询帖子并转换为PostResponse
            // 这里需要调用PostService来获取完整的PostResponse
            // 暂时返回空结果
            
            return PageResult.empty();

        } catch (Exception e) {
            log.error("从缓存构建分页结果失败", e);
            return PageResult.empty();
        }
    }

    /**
     * 构建分页结果
     * 
     * @param posts 帖子列表
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    private PageResult<PostResponse> buildPageResult(List<PostEntity> posts, 
                                                      int pageNum, int pageSize) {
        if (posts == null || posts.isEmpty()) {
            return PageResult.empty();
        }

        try {
            // 计算分页
            int start = (pageNum - 1) * pageSize;
            int end = Math.min(start + pageSize, posts.size());

            if (start >= posts.size()) {
                return PageResult.empty();
            }

            List<PostEntity> pagePosts = posts.subList(start, end);

            // TODO: 转换为PostResponse
            // 这里需要调用PostService的转换方法
            // 暂时返回空结果
            
            return PageResult.empty();

        } catch (Exception e) {
            log.error("构建分页结果失败", e);
            return PageResult.empty();
        }
    }

    /**
     * 异步刷新用户画像
     * 
     * @param userId 用户ID
     */
    @Async
    public void refreshUserProfileAsync(Long userId) {
        if (userId == null) {
            return;
        }

        try {
            log.info("异步刷新用户画像: userId={}", userId);
            
            // 刷新用户画像
            userProfileService.refreshUserProfile(userId);
            
            // 清除推荐缓存
            clearRecommendCache(userId);
            
            log.info("用户画像刷新完成: userId={}", userId);

        } catch (Exception e) {
            log.error("异步刷新用户画像失败: userId={}", userId, e);
        }
    }

    /**
     * 预热推荐缓存（批量为活跃用户生成推荐）
     * 由定时任务调用
     * 
     * @param userIds 用户ID列表
     * @return 成功数量
     */
    public int warmupRecommendCache(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return 0;
        }

        int successCount = 0;
        log.info("开始预热推荐缓存: userCount={}", userIds.size());

        for (Long userId : userIds) {
            try {
                // 执行推荐并缓存
                List<PostEntity> posts = executeRecommendation(userId, 20);
                
                if (!posts.isEmpty()) {
                    cacheRecommendations(userId, posts);
                    successCount++;
                }

            } catch (Exception e) {
                log.error("预热推荐缓存失败: userId={}", userId, e);
            }
        }

        log.info("推荐缓存预热完成: total={}, success={}", userIds.size(), successCount);
        return successCount;
    }
}
