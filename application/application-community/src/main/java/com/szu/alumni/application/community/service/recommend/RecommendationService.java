package com.szu.alumni.application.community.service.recommend;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.template.CacheAsyncHelper;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.recommend.PostCandidate;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.post.response.PostResponse;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.utils.FindUtils;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.recommend.RecommendCacheDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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
    // 调用RecommendCacheDao保存/读取推荐缓存记录（用于数据分析）
    private final RecommendCacheDao recommendCacheDao;
    private final RedisClient redisClient;
    private final PostDao postDao;
    private final CacheAsyncHelper cacheAsyncHelper;

    // 召回倍数（召回数量 = 每页大小 * 50，保证精排有足够的候选集）
    private static final int RECALL_MULTIPLIER = 50;

    /**
     * 推荐帖子（主入口）
     * 流程：读Redis缓存 → 缓存未命中则执行召回+精排 → 写缓存 → 分页返回
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @return 推荐帖子列表
     */
    public List<PostEntity> recommendPosts(Integer pageNum, Integer pageSize) {
        // 从UserContextHolder获取当前登录用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 计算本次请求的分页范围
        int start = (pageNum - 1) * pageSize;
        int end = start + pageSize;

        try {
            // 1. 先读Redis推荐缓存，命中则直接分页返回
            List<Long> cachedPostIds = getCachedRecommendations(userId);

            if (ObjectUtils.isNotEmpty(cachedPostIds)) {
                log.info("命中推荐缓存: userId={}, cacheSize={}", userId, cachedPostIds.size());
                List<Long> postIds = FindUtils.subList(cachedPostIds, start, end);
                return postDao.listByIds(postIds);
            }

            // 2. 缓存未命中，执行召回和精排
            List<PostEntity> rankedPosts = executeRecommendation(userId, pageSize);

            // 3. 写入缓存（Redis + MySQL）
            cacheRecommendations(userId, rankedPosts);

            return FindUtils.subList(rankedPosts, start, end);

        } catch (Exception e) {
            log.error("推荐失败: userId={}", userId, e);
            return List.of();
        }
    }

    /**
     * 执行推荐（召回 + 精排）
     *
     * @param userId   用户ID
     * @param pageSize 每页大小（影响召回数量）
     * @return 精排后的帖子列表
     */
    private List<PostEntity> executeRecommendation(Long userId, int pageSize) {
        // 召回量 = pageSize × 50，确保精排有足够候选
        int recallSize = pageSize * RECALL_MULTIPLIER;

        // 多路并行召回
        List<PostCandidate> candidates = recallService.recallPosts(userId, recallSize);

        if (candidates.isEmpty()) {
            log.warn("召回无结果: userId={}", userId);
            return new ArrayList<>();
        }

        log.info("召回完成: userId={}, candidateCount={}", userId, candidates.size());

        // 精排打分排序
        List<PostEntity> rankedPosts = rankingService.rankPosts(userId, candidates);

        log.info("精排完成: userId={}, rankedCount={}", userId, rankedPosts.size());

        return rankedPosts;
    }

    /**
     * 从Redis读取推荐缓存
     *
     * @param userId 用户ID
     * @return 帖子ID列表，缓存未命中返回null
     */
    private List<Long> getCachedRecommendations(Long userId) {
        try {
            // 使用CacheConstants生成统一的缓存键
            String cacheKey = CacheConstants.getRecommendPostsKey(userId);
            // 读取Redis List（0到-1表示获取全部）
            return redisClient.range(cacheKey, 0, -1);
        } catch (Exception e) {
            log.error("获取推荐缓存失败: userId={}", userId, e);
        }
        return null;
    }

    /**
     * 缓存推荐结果
     * 同时写入Redis（主缓存）和MySQL（用于数据分析）
     *
     * @param userId 用户ID
     * @param posts  精排后的帖子列表
     */
    private void cacheRecommendations(Long userId, List<PostEntity> posts) {
        if (posts == null || posts.isEmpty()) {
            return;
        }

        try {
            List<Long> postIds = posts.stream()
                    .map(PostEntity::getId)
                    .collect(Collectors.toList());

            // 写入Redis List，设置30分钟过期
            String cacheKey = CacheConstants.getRecommendPostsKey(userId);
            redisClient.delete(cacheKey);
            List<Object> objectList = new ArrayList<>(postIds);
            redisClient.rightPushAll(cacheKey, objectList, CacheConstants.ExpireTime.RECOMMEND_POSTS_EXPIRE);

            // 同步保存到MySQL（用于分析），调用RecommendCacheDao.saveCache避免在Service层写Wrapper
            int expireMinutes = (int) (CacheConstants.ExpireTime.RECOMMEND_POSTS_EXPIRE / 60);
            recommendCacheDao.saveCache(userId, "POST", postIds, expireMinutes);

            log.debug("缓存推荐结果: userId={}, count={}", userId, postIds.size());

        } catch (Exception e) {
            log.error("缓存推荐结果失败: userId={}", userId, e);
        }
    }

    /**
     * 清除推荐缓存
     * 用户产生新行为时调用，确保下次请求重新计算
     *
     * @param userId 用户ID
     */
    public void clearRecommendCache(Long userId) {
        if (userId == null) {
            return;
        }

        try {
            String cacheKey = CacheConstants.getRecommendPostsKey(userId);
            redisClient.delete(cacheKey);
            log.info("清除推荐缓存: userId={}", userId);
        } catch (Exception e) {
            log.error("清除推荐缓存失败: userId={}", userId, e);
        }
    }

    /**
     * 异步刷新用户画像（通过CacheAsyncHelper提交，使用cacheAsyncExecutor线程池）
     * 供RecommendController调用
     *
     * @param userId 用户ID
     */
    public void refreshUserProfileAsync(Long userId) {
        if (userId == null) {
            return;
        }

        // 使用CacheAsyncHelper提交异步任务，避免@Async自调用代理失效
        cacheAsyncHelper.execute(() -> {
            try {
                log.info("异步刷新用户画像: userId={}", userId);

                // 刷新用户画像（内部会清除画像缓存并重新计算）
                userProfileService.refreshUserProfile(userId);

                // 同时清除推荐缓存，确保下次推荐使用新画像
                clearRecommendCache(userId);

                log.info("用户画像刷新完成: userId={}", userId);
            } catch (Exception e) {
                log.error("异步刷新用户画像失败: userId={}", userId, e);
            }
        });
    }

    /**
     * 预热推荐缓存（批量为活跃用户生成推荐）
     * 由定时任务（每天04:00）调用
     *
     * @param userIds 用户ID列表
     * @return 预热成功的用户数量
     */
    public int warmupRecommendCache(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return 0;
        }

        int successCount = 0;
        log.info("开始预热推荐缓存: userCount={}", userIds.size());

        for (Long userId : userIds) {
            try {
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

    /**
     * 保留方法（暂未使用）：从缓存构建分页结果
     */
    private PageResult<PostResponse> buildPageResult(List<PostEntity> posts, int pageNum, int pageSize) {
        return PageResult.empty();
    }
}
