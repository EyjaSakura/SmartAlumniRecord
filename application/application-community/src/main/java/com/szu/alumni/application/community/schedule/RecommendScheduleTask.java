package com.szu.alumni.application.community.schedule;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.szu.alumni.application.community.embedding.PostEmbeddingGenerator;
import com.szu.alumni.application.community.service.recommend.RecommendationService;
import com.szu.alumni.application.community.service.recommend.UserProfileService;
import com.szu.alumni.application.community.service.recommend.VectorStoreService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.entity.recommend.UserBehaviorEntity;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.recommend.UserBehaviorDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 推荐系统定时任务
 * 负责更新热门缓存、帖子向量、用户画像等
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RecommendScheduleTask {

    private final PostDao postDao;
    private final UserBehaviorDao userBehaviorDao;
    private final VectorStoreService vectorStoreService;
    private final UserProfileService userProfileService;
    private final PostEmbeddingGenerator embeddingGenerator;
    private final RecommendationService recommendationService;
    private final RedisClient redisClient;

    /**
     * 每小时更新热门帖子缓存
     * Cron表达式: 每小时的第0分钟执行
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void updateHotPostsCache() {
        log.info("======= 开始更新热门帖子缓存 =======");
        long startTime = System.currentTimeMillis();

        try {
            // 1. 查询最近24小时的帖子
            LocalDateTime startDateTime = LocalDateTime.now().minusHours(24);
            
            LambdaQueryWrapper<PostEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PostEntity::getStatus, PostStatusEnum.NORMAL.getValue())
                   .ge(PostEntity::getCreateTime, startDateTime);

            // 先查询所有符合条件的帖子
            List<PostEntity> posts = postDao.list(wrapper);

            // 在内存中按热度分降序排序，取前1000条
            // 原因：calculateHotScore是Java方法，不能作为LambdaQueryWrapper的orderByDesc参数
            posts = posts.stream()
                .sorted((a, b) -> Double.compare(calculateHotScore(b), calculateHotScore(a)))
                .limit(1000)
                .collect(Collectors.toList());

            // 2. 提取帖子ID
            List<Long> hotPostIds = posts.stream()
                .map(PostEntity::getId)
                .collect(Collectors.toList());

            if (hotPostIds.isEmpty()) {
                log.warn("最近24小时无热门帖子");
                return;
            }

            // 3. 更新到Redis
            // 使用CacheConstants获取缓存键
            String cacheKey = CacheConstants.HOT_POSTS_CACHE_KEY;
            // 删除旧缓存
            redisClient.delete(cacheKey);
            // 将Long转换为Object列表
            List<Object> objectList = new ArrayList<>(hotPostIds);
            // 写入新缓存并设置过期时间（使用CacheConstants中的过期时间）
            redisClient.rightPushAll(cacheKey, objectList, CacheConstants.ExpireTime.HOT_POSTS_EXPIRE);

            long costTime = System.currentTimeMillis() - startTime;
            log.info("热门帖子缓存更新完成: count={}, costTime={}ms", hotPostIds.size(), costTime);

        } catch (Exception e) {
            log.error("更新热门帖子缓存失败", e);
        }
    }

    /**
     * 每天凌晨2点更新帖子向量
     * Cron表达式: 每天凌晨2点执行
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void updatePostVectors() {
        log.info("======= 开始批量更新帖子向量 =======");
        long startTime = System.currentTimeMillis();

        try {
            // 1. 查询最近7天发布的帖子
            LocalDateTime startDateTime = LocalDateTime.now().minusDays(7);
            
            LambdaQueryWrapper<PostEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PostEntity::getStatus, PostStatusEnum.NORMAL.getValue())
                   .ge(PostEntity::getCreateTime, startDateTime);

            // 查询帖子列表
            List<PostEntity> posts = postDao.list(wrapper);

            if (posts.isEmpty()) {
                log.info("最近7天无新帖子");
                return;
            }

            // 2. 批量生成并存储向量
            int successCount = 0;
            int totalCount = posts.size();

            for (PostEntity post : posts) {
                try {
                    // 调用PostEmbeddingGenerator生成帖子向量
                    float[] vector = embeddingGenerator.generatePostVector(post);
                    
                    // 调用VectorStoreService存储向量到RedisStack
                    if (vectorStoreService.storePostVector(post.getId(), vector, post)) {
                        successCount++;
                    }

                    // 每处理100个帖子输出一次日志
                    if (successCount % 100 == 0) {
                        log.info("帖子向量更新进度: {}/{}", successCount, totalCount);
                    }

                } catch (Exception e) {
                    log.error("更新帖子向量失败: postId={}", post.getId(), e);
                }
            }

            long costTime = System.currentTimeMillis() - startTime;
            log.info("帖子向量更新完成: total={}, success={}, costTime={}ms", 
                totalCount, successCount, costTime);

        } catch (Exception e) {
            log.error("批量更新帖子向量失败", e);
        }
    }

    /**
     * 每天凌晨3点更新活跃用户画像
     * Cron表达式: 每天凌晨3点执行
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void updateUserProfiles() {
        log.info("======= 开始批量更新用户画像 =======");
        long startTime = System.currentTimeMillis();

        try {
            // 1. 查询最近7天活跃的用户ID
            LocalDateTime startDateTime = LocalDateTime.now().minusDays(7);
            
            LambdaQueryWrapper<UserBehaviorEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(UserBehaviorEntity::getCreateTime, startDateTime)
                   .select(UserBehaviorEntity::getUserId);

            // 查询用户行为记录
            List<UserBehaviorEntity> behaviors = userBehaviorDao.list(wrapper);

            // 提取唯一用户ID
            List<Long> activeUserIds = behaviors.stream()
                .map(UserBehaviorEntity::getUserId)
                .distinct()
                .collect(Collectors.toList());

            if (activeUserIds.isEmpty()) {
                log.info("最近7天无活跃用户");
                return;
            }

            // 2. 批量更新用户画像
            int successCount = 0;
            int totalCount = activeUserIds.size();

            for (Long userId : activeUserIds) {
                try {
                    // 调用UserProfileService保存用户画像（包含向量和偏好）
                    if (userProfileService.saveUserProfile(userId)) {
                        successCount++;
                    }

                    // 每处理100个用户输出一次日志
                    if (successCount % 100 == 0) {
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
     * 为活跃用户提前生成推荐结果
     */
    @Scheduled(cron = "0 0 4 * * ?")
    public void warmupRecommendCache() {
        log.info("======= 开始预热推荐缓存 =======");
        long startTime = System.currentTimeMillis();

        try {
            // 1. 查询最近3天活跃的用户
            LocalDateTime startDateTime = LocalDateTime.now().minusDays(3);
            
            LambdaQueryWrapper<UserBehaviorEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(UserBehaviorEntity::getCreateTime, startDateTime)
                   .select(UserBehaviorEntity::getUserId);

            // 查询用户行为记录
            List<UserBehaviorEntity> behaviors = userBehaviorDao.list(wrapper);

            // 提取唯一用户ID（限制数量，避免过载）
            List<Long> activeUserIds = behaviors.stream()
                .map(UserBehaviorEntity::getUserId)
                .distinct()
                .limit(500) // 只为前500个活跃用户预热
                .collect(Collectors.toList());

            if (activeUserIds.isEmpty()) {
                log.info("无需预热推荐缓存");
                return;
            }

            // 2. 调用RecommendationService批量预热推荐缓存
            int successCount = recommendationService.warmupRecommendCache(activeUserIds);

            long costTime = System.currentTimeMillis() - startTime;
            log.info("推荐缓存预热完成: total={}, success={}, costTime={}ms", 
                activeUserIds.size(), successCount, costTime);

        } catch (Exception e) {
            log.error("预热推荐缓存失败", e);
        }
    }

    /**
     * 每周日凌晨1点清理过期的推荐缓存
     */
    @Scheduled(cron = "0 0 1 ? * SUN")
    public void cleanExpiredCache() {
        log.info("======= 开始清理过期推荐缓存 =======");
        long startTime = System.currentTimeMillis();

        try {
            // TODO: 实现清理逻辑
            // 1. 从数据库查询过期的缓存记录
            // 2. 删除Redis中对应的key
            // 3. 删除数据库中的过期记录

            long costTime = System.currentTimeMillis() - startTime;
            log.info("过期缓存清理完成: costTime={}ms", costTime);

        } catch (Exception e) {
            log.error("清理过期缓存失败", e);
        }
    }

    /**
     * 计算帖子热度分
     * 用于排序
     * 
     * @param post 帖子
     * @return 热度分
     */
    private double calculateHotScore(PostEntity post) {
        int likeCount = post.getLikeCount() != null ? post.getLikeCount() : 0;
        int commentCount = post.getCommentCount() != null ? post.getCommentCount() : 0;
        int shareCount = post.getShareCount() != null ? post.getShareCount() : 0;

        return likeCount + commentCount * 2.0 + shareCount * 3.0;
    }
}
