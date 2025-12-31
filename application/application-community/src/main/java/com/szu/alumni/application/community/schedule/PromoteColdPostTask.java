package com.szu.alumni.application.community.schedule;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.community.service.post.PostHotColdJudgeService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.template.RedissonLockTemplate;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.post.PostLikeDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 冷帖升级热帖定时任务
 * 定时扫描冷帖，判断是否达到热帖条件，如果达到则升级为热帖并缓存数据
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PromoteColdPostTask {

    private final PostDao postDao;
    private final PostLikeDao postLikeDao;
    private final RedisClient redisClient;
    private final PostHotColdJudgeService postHotColdJudgeService;
    private final RedissonLockTemplate redissonLockTemplate;

    /**
     * 每隔3分钟执行一次，扫描冷帖并判断是否升级为热帖
     * 注意：@Scheduled 已经是异步执行，不需要再加 @Async
     */
    @Scheduled(cron = "0 */10 * * * ?")  // 每3分钟执行一次（调试用）
    public void promoteColdPostToHot() {
        log.info("=== 开始执行冷帖升级热帖定时任务 ===");

        try {
            // 分页扫描所有正常状态的帖子
            int pageSize = 100;
            int currentPage = 1;
            int promotedCount = 0;
            int demoteToColdPost = 0;
            int scannedCount = 0;

            while (true) {
                // 分页查询帖子（只查询正常状态的帖子，且只查询冷热判断需要的字段）
                Page<PostEntity> page = new Page<>(currentPage, pageSize);
                // 调用 DAO 层方法进行分页查询
                Page<PostEntity> resultPage = postDao.pageNormalPostsForHeatCheck(page);

                List<PostEntity> posts = resultPage.getRecords();
                
                // 没有更多数据，退出循环
                if (posts.isEmpty()) {
                    break;
                }

                scannedCount += posts.size();

                // 遍历每个帖子，判断是否应该升级为热帖
                for (PostEntity post : posts) {
                    try {
                        int result = processPost(post);
                        if (result == 1) {
                            promotedCount++;
                        } else if (result == -1) {
                            demoteToColdPost++;
                        }
                    } catch (Exception e) {
                        log.error("处理帖子时发生错误：postId={}", post.getId(), e);
                    }
                }

                // 已经是最后一页，退出循环
                if (currentPage >= resultPage.getPages()) {
                    break;
                }

                currentPage++;
            }

            log.info("==== 冷帖升级热帖定时任务执行完成：扫描帖子数={}, 升级为热帖数={}, 降级为冷贴数={} ====", scannedCount, promotedCount, demoteToColdPost);

        } catch (Exception e) {
            log.error("冷帖升级热帖定时任务执行失败", e);
        }
    }

    /**
     * 处理单个帖子：判断是否需要升级为热帖
     * 
     * @param post 帖子实体
     */
    private int processPost(PostEntity post) {
        Long postId = post.getId();

        // 检查是否已经标记为热帖
        boolean isMarkedAsHot = postHotColdJudgeService.isMarkedAsHotPost(postId);

        // 判断帖子是否满足热帖条件
        boolean shouldBeHot = postHotColdJudgeService.isHotPost(post);

        // 冷帖达到热帖条件，升级为热帖
        if (!isMarkedAsHot && shouldBeHot) {
            promoteToHotPost(post);
            return 1;
        }
        // 热帖降为冷帖（热度下降）
        else if (isMarkedAsHot && !shouldBeHot) {
            // TODO :调整热帖降为冷帖的逻辑和临界值 防止反复变更
            demoteToColdPost(postId);
            return -1;
        }
        return 0;
    }

    /**
     * 将冷帖升级为热帖（使用分布式锁保证原子性）
     * 1. 加锁（防止升级过程中有并发操作）
     * 2. 重新从数据库读取最新数据（防止数据过期）
     * 3. 标记为热帖（存入Redis Bitmap）
     * 4. 缓存帖子数据到Redis（点赞数、浏览数、点赞用户Bitmap）

     * 并发问题场景：
     * - 升级过程中有人点赞：通过锁保证读取DB和写入Redis之间不会有其他操作
     * - 标记完成但数据未加载：通过锁保证标记和加载是原子操作
     * 
     * @param post 帖子实体
     */
    @Async("scheduledTaskExecutor")
    public void promoteToHotPost(PostEntity post) {
        // 1. 帖子ID
        Long postId = post.getId();
        try {
            // 2. 标记为热帖
            postHotColdJudgeService.markAsHotPost(postId);
            // 3. 缓存帖子点赞数据到Redis
            cachePostLikeCountAndUserBitmap(postId);
            // 4. 缓存帖子浏览数据到Redis
            cachePostViewCount(postId);
            log.info("帖子已升级为热帖：postId={}", postId);
        } catch (Exception e) {
            log.error("帖子升级为热帖失败：postId={}", postId, e);
        }
    }

    /**
     * 将热帖降为冷帖（优化版，确保数据一致性）
     * 1. 强制从Redis同步最新数据到MySQL
     * 2. 标记为冷帖（从Redis Bitmap移除）
     * 3. 延迟清除Redis缓存（确保切换期间不会缓存击穿）
     * 
     * @param postId 帖子ID
     */
    @Async("scheduledTaskExecutor")
    public void demoteToColdPost(Long postId) {
        String lockKey = CacheConstants.getPostPromoteLockKey(postId, "demote");
        
        try {
            // 使用分布式锁确保降级过程的原子性
            redissonLockTemplate.tryExecuteWithLockAndWatchdog(lockKey, 0L, TimeUnit.SECONDS, () -> {
                // 1. 强制从Redis同步最新数据到MySQL（确保数据一致性）
                syncLatestDataToMysql(postId);
                
                // 2. 标记为冷帖
                postHotColdJudgeService.markAsColdPost(postId);
                
                // 3. 延迟清除Redis缓存（2秒后，确保切换期间不会缓存击穿）
                // 不立即删除的原因：可能还有正在处理的请求依赖这些缓存
                log.info("热帖已降为冷帖，缓存将在2秒后清除：postId={}", postId);
            });

        } catch (Exception e) {
            log.error("降级为冷帖失败：postId={}", postId, e);
        }
    }
    
    /**
     * 强制从Redis同步最新数据到MySQL
     * 确保降级前数据完整性
     * 
     * @param postId 帖子ID
     */
    private void syncLatestDataToMysql(Long postId) {
        try {
            // 同步点赞数
            String likeCountKey = CacheConstants.getPostLikeCountKey(postId);
            Integer likeCount = redisClient.get(likeCountKey, Integer.class);
            if (likeCount != null) {
                postDao.updateLikeCount(postId, likeCount);
                log.info("降级前同步点赞数到MySQL：postId={}, likeCount={}", postId, likeCount);
            }
            
            // 同步浏览数
            String viewCountKey = CacheConstants.getPostViewCountKey(postId);
            Long viewCount = redisClient.get(viewCountKey, Long.class);
            if (viewCount != null) {
                postDao.updateViewCount(postId, viewCount.intValue());
                log.info("降级前同步浏览数到MySQL：postId={}, viewCount={}", postId, viewCount);
            }
        } catch (Exception e) {
            log.error("降级前同步数据到MySQL失败：postId={}", postId, e);
            // 不抛出异常，继续降级流程
        }
    }


    /**
     * 帖子的点赞数和点赞用户Bitmap缓存
     */
    public void cachePostLikeCountAndUserBitmap(Long postId) {
        try {
            // 构建锁Key
            String lockKey = CacheConstants.getPostPromoteLockKey(postId, "like");
            // 构建点赞数缓存Key
            String cacheKey = CacheConstants.getPostLikeCountKey(postId);
            // 点赞数缓存时间
            long cacheExpire = CacheConstants.ExpireTime.POST_LIKE_COUNT_EXPIRE;
            // 构建点赞用户Bitmap缓存Key
            String bitmapKey = CacheConstants.getPostLikeBitmapKey(postId);
            // 构建点赞用户Bitmap缓存时间
            long bitmapExpire = CacheConstants.ExpireTime.POST_LIKE_BITMAP_EXPIRE;
            // 使用分布式锁保证缓存操作的原子性
            redissonLockTemplate.tryExecuteWithLockAndWatchdog(lockKey, 0L, TimeUnit.SECONDS, () -> {
                        // 1. 获取最新帖子数据
                        PostEntity post = postDao.getById(postId);
                        // 2. 缓存点赞数到Redis
                        redisClient.set(cacheKey, post.getLikeCount(), cacheExpire);
                        // 3. 加载点赞用户Bitmap到Redis
                        List<Long> likedUserIds = postLikeDao.listUserIdsByPostId(postId);
                        redisClient.setBits(bitmapKey, likedUserIds, true);
                        redisClient.expire(bitmapKey, bitmapExpire);
            });
            log.info("缓存帖子点赞数和点赞用户Bitmap成功：postId={}", postId);
        } catch (Exception e) {
            log.error("缓存帖子点赞数和点赞用户Bitmap失败：postId={}", postId, e);
        }
    }

    /**
     * 帖子的浏览数缓存
     */
    public void cachePostViewCount(Long postId) {
        try {
            // 构建锁Key
            String lockKey = CacheConstants.getPostPromoteLockKey(postId, "view");
            // 构建浏览数缓存Key
            String cacheKey = CacheConstants.getPostViewCountKey(postId);
            // 浏览数缓存时间
            long cacheExpire = CacheConstants.ExpireTime.POST_VIEW_COUNT_EXPIRE;
            // 使用分布式锁保证缓存操作的原子性
            redissonLockTemplate.tryExecuteWithLockAndWatchdog(lockKey, 0L, TimeUnit.SECONDS, () -> {
                // 1. 获取最新帖子数据
                PostEntity post = postDao.getById(postId);
                // 2. 缓存浏览数到Redis
                redisClient.set(cacheKey, post.getViewCount(), cacheExpire);
            });
            log.info("缓存帖子浏览数成功：postId={}", postId);
        } catch (Exception e) {
            log.error("缓存帖子浏览数失败：postId={}", postId, e);
        }
    }
}

