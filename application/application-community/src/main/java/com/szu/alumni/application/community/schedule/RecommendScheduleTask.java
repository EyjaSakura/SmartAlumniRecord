package com.szu.alumni.application.community.schedule;

import com.szu.alumni.application.community.embedding.PostEmbeddingGenerator;
import com.szu.alumni.application.community.service.recommend.RecommendationService;
import com.szu.alumni.application.community.service.recommend.UserProfileService;
import com.szu.alumni.application.community.service.recommend.VectorStoreService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.recommend.RecommendCacheDao;
import com.szu.alumni.component.repository.dao.recommend.UserBehaviorDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 推荐系统定时任务
 * 负责更新热门缓存、帖子向量、用户画像等周期性工作
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RecommendScheduleTask {

    // PostDao和UserBehaviorDao提供推荐专用查询，禁止在定时任务中构建LambdaQueryWrapper
    private final PostDao postDao;
    private final UserBehaviorDao userBehaviorDao;
    private final RecommendCacheDao recommendCacheDao;
    private final VectorStoreService vectorStoreService;
    private final UserProfileService userProfileService;
    private final PostEmbeddingGenerator embeddingGenerator;
    private final RecommendationService recommendationService;
    private final RedisClient redisClient;

    /**
     * 每小时更新热门帖子缓存
     * Cron: 每小时整点执行
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void updateHotPostsCache() {
        log.info("======= 开始更新热门帖子缓存 =======");
        long startTime = System.currentTimeMillis();

        try {
            // 调用PostDao推荐专用方法：DB层计算热度，取最近24小时Top1000
            LocalDateTime since = LocalDateTime.now().minusHours(24);
            List<Long> hotPostIds = postDao.listHotPostIds(since, 1000);

            if (hotPostIds.isEmpty()) {
                log.warn("最近24小时无热门帖子");
                return;
            }

            // 更新Redis缓存（1小时有效）
            String cacheKey = CacheConstants.HOT_POSTS_CACHE_KEY;
            redisClient.delete(cacheKey);
            List<Object> objectList = new ArrayList<>(hotPostIds);
            redisClient.rightPushAll(cacheKey, objectList, CacheConstants.ExpireTime.HOT_POSTS_EXPIRE);

            long costTime = System.currentTimeMillis() - startTime;
            log.info("热门帖子缓存更新完成: count={}, costTime={}ms", hotPostIds.size(), costTime);

        } catch (Exception e) {
            log.error("更新热门帖子缓存失败", e);
        }
    }

    /**
     * 每天凌晨2点批量更新帖子向量
     * 针对最近7天的新帖子重新生成512维特征向量
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void updatePostVectors() {
        log.info("======= 开始批量更新帖子向量 =======");
        long startTime = System.currentTimeMillis();

        try {
            // 调用PostDao推荐专用方法：查询最近7天的正常状态帖子
            LocalDateTime since = LocalDateTime.now().minusDays(7);
            List<PostEntity> posts = postDao.listRecentByStatus(since);

            if (posts.isEmpty()) {
                log.info("最近7天无新帖子");
                return;
            }

            int successCount = 0;
            int skippedCount = 0;
            int totalCount = posts.size();

            for (PostEntity post : posts) {
                try {
                    // 检查是否需要（重新）向量化：已有向量且标签未变则跳过，避免重复调用 DashScope API
                    if (!vectorStoreService.needsVectorUpdate(post)) {
                        skippedCount++;
                        log.debug("帖子向量已是最新，跳过: postId={}", post.getId());
                        continue;
                    }

                    // 生成帖子特征向量（调用 DashScope Embedding）
                    float[] vector = embeddingGenerator.generatePostVector(post);
                    // 存储到 RedisStack，同时更新 tb_post_vector_meta 的 tagsHash
                    if (vectorStoreService.storePostVector(post.getId(), vector, post)) {
                        successCount++;
                    }

                    // 每处理100个帖子输出一次进度日志
                    if (successCount % 100 == 0 && successCount > 0) {
                        log.info("帖子向量更新进度: {}/{}", successCount, totalCount);
                    }
                } catch (Exception e) {
                    log.error("更新帖子向量失败: postId={}", post.getId(), e);
                }
            }

            long costTime = System.currentTimeMillis() - startTime;
            log.info("帖子向量更新完成: total={}, updated={}, skipped={}, costTime={}ms",
                    totalCount, successCount, skippedCount, costTime);

        } catch (Exception e) {
            log.error("批量更新帖子向量失败", e);
        }
    }

    /**
     * 每天凌晨3点批量更新活跃用户画像
     * 针对最近7天有行为的用户重新计算兴趣向量和标签偏好
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void updateUserProfiles() {
        log.info("======= 开始批量更新用户画像 =======");
        long startTime = System.currentTimeMillis();

        try {
            // 调用UserBehaviorDao推荐专用方法：查询最近7天活跃用户（去重）
            LocalDateTime since = LocalDateTime.now().minusDays(7);
            List<Long> activeUserIds = userBehaviorDao.listActiveUserIds(since);

            if (activeUserIds.isEmpty()) {
                log.info("最近7天无活跃用户");
                return;
            }

            int successCount = 0;
            int totalCount = activeUserIds.size();

            for (Long userId : activeUserIds) {
                try {
                    // 刷新用户画像（内部会清除缓存并重新计算）
                    if (userProfileService.saveUserProfile(userId)) {
                        successCount++;
                    }

                    // 每处理100个用户输出一次进度日志
                    if (successCount % 100 == 0 && successCount > 0) {
                        log.info("用户画像更新进度: {}/{}", successCount, totalCount);
                    }
                } catch (Exception e) {
                    log.error("更新用户画像失败: userId={}", userId, e);
                }
            }

            long costTime = System.currentTimeMillis() - startTime;
            log.info("用户画像更新完成: total={}, success={}, costTime={}ms",
                    totalCount, successCount, costTime);

        } catch (Exception e) {
            log.error("批量更新用户画像失败", e);
        }
    }

    /**
     * 每天凌晨4点预热推荐缓存
     * 为最近3天活跃的前500个用户提前生成推荐结果
     */
    @Scheduled(cron = "0 0 4 * * ?")
    public void warmupRecommendCache() {
        log.info("======= 开始预热推荐缓存 =======");
        long startTime = System.currentTimeMillis();

        try {
            // 调用UserBehaviorDao推荐专用方法：查询最近3天活跃用户
            LocalDateTime since = LocalDateTime.now().minusDays(3);
            List<Long> activeUserIds = userBehaviorDao.listActiveUserIds(since);

            // 只为前500个活跃用户预热，避免过载
            List<Long> targetUserIds = activeUserIds.stream().limit(500).toList();

            if (targetUserIds.isEmpty()) {
                log.info("无需预热推荐缓存");
                return;
            }

            // 调用RecommendationService批量预热
            int successCount = recommendationService.warmupRecommendCache(targetUserIds);

            long costTime = System.currentTimeMillis() - startTime;
            log.info("推荐缓存预热完成: total={}, success={}, costTime={}ms",
                    targetUserIds.size(), successCount, costTime);

        } catch (Exception e) {
            log.error("预热推荐缓存失败", e);
        }
    }

    /**
     * 每周日凌晨1点清理过期的推荐缓存（MySQL数据）
     * 调用RecommendCacheDao的deleteExpiredCache方法
     */
    @Scheduled(cron = "0 0 1 ? * SUN")
    public void cleanExpiredCache() {
        log.info("======= 开始清理过期推荐缓存 =======");
        long startTime = System.currentTimeMillis();

        try {
            // 调用RecommendCacheDao删除MySQL中已过期的推荐缓存记录
            int deletedCount = recommendCacheDao.deleteExpiredCache();

            long costTime = System.currentTimeMillis() - startTime;
            log.info("过期缓存清理完成: deletedCount={}, costTime={}ms", deletedCount, costTime);

        } catch (Exception e) {
            log.error("清理过期缓存失败", e);
        }
    }
}
