package com.szu.alumni.application.community.service.recommend;

import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.recommend.PostCandidate;
import com.szu.alumni.component.common.entity.friend.FriendshipEntity;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.repository.dao.friend.FriendshipDao;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 多路召回服务
 * 并行执行4路召回策略：向量召回、好友动态召回、热门召回、标签召回
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecallService {

    private final VectorStoreService vectorStoreService;
    private final UserProfileService userProfileService;
    // PostDao调用推荐专用方法，禁止在Service层构建LambdaQueryWrapper
    private final PostDao postDao;
    private final FriendshipDao friendshipDao;
    private final RedisClient redisClient;

    // 4路召回比例配置（总和=1.0）
    // 去掉班级召回后重新分配：向量40%、好友30%、热门20%、标签10%
    private static final double VECTOR_RATIO = 0.40;   // 向量召回 40%
    private static final double FRIEND_RATIO = 0.30;   // 好友动态召回 30%
    private static final double HOT_RATIO    = 0.20;   // 热门召回 20%
    private static final double TAG_RATIO    = 0.10;   // 标签召回 10%

    /**
     * 4路并行召回编排
     *
     * @param userId    用户ID
     * @param totalSize 总召回数量
     * @return 候选帖子列表（ConcurrentSet自动去重后转List）
     */
    public List<PostCandidate> recallPosts(Long userId, int totalSize) {
        // 使用AssertUtil校验入口参数
        AssertUtil.notNull(userId, "用户ID不能为空");

        if (totalSize <= 0) {
            return new ArrayList<>();
        }

        log.info("开始多路召回: userId={}, totalSize={}", userId, totalSize);
        long startTime = System.currentTimeMillis();

        // 使用线程安全的Set自动对候选帖子去重
        Set<PostCandidate> candidates = ConcurrentHashMap.newKeySet();

        // 按比例计算各路召回数量
        int vectorSize = (int) (totalSize * VECTOR_RATIO);
        int friendSize = (int) (totalSize * FRIEND_RATIO);
        int hotSize    = (int) (totalSize * HOT_RATIO);
        int tagSize    = (int) (totalSize * TAG_RATIO);

        // 并行执行4路召回，任意一路失败不影响其他路
        CompletableFuture<Void> vectorFuture = CompletableFuture.runAsync(() -> {
            try {
                List<PostCandidate> result = recallByVector(userId, vectorSize);
                candidates.addAll(result);
                log.debug("向量召回完成: size={}", result.size());
            } catch (Exception e) {
                log.error("向量召回失败: userId={}", userId, e);
            }
        });

        CompletableFuture<Void> friendFuture = CompletableFuture.runAsync(() -> {
            try {
                List<PostCandidate> result = recallByFriends(userId, friendSize);
                candidates.addAll(result);
                log.debug("好友召回完成: size={}", result.size());
            } catch (Exception e) {
                log.error("好友召回失败: userId={}", userId, e);
            }
        });

        CompletableFuture<Void> hotFuture = CompletableFuture.runAsync(() -> {
            try {
                List<PostCandidate> result = recallByHot(hotSize);
                candidates.addAll(result);
                log.debug("热门召回完成: size={}", result.size());
            } catch (Exception e) {
                log.error("热门召回失败", e);
            }
        });

        CompletableFuture<Void> tagFuture = CompletableFuture.runAsync(() -> {
            try {
                List<PostCandidate> result = recallByTags(userId, tagSize);
                candidates.addAll(result);
                log.debug("标签召回完成: size={}", result.size());
            } catch (Exception e) {
                log.error("标签召回失败: userId={}", userId, e);
            }
        });

        // 等待所有召回完成
        CompletableFuture.allOf(vectorFuture, friendFuture, hotFuture, tagFuture).join();

        long costTime = System.currentTimeMillis() - startTime;
        log.info("多路召回完成: userId={}, candidateCount={}, costTime={}ms",
                userId, candidates.size(), costTime);

        return new ArrayList<>(candidates);
    }

    /**
     * 向量召回
     * 基于用户兴趣向量，通过RedisStack KNN检索语义相似的帖子
     *
     * @param userId 用户ID
     * @param size   召回数量
     * @return 候选列表
     */
    private List<PostCandidate> recallByVector(Long userId, int size) {
        if (size <= 0) {
            return new ArrayList<>();
        }

        try {
            // 获取用户兴趣向量（走Redis缓存）
            float[] userVector = userProfileService.buildUserInterestVector(userId);

            // RedisStack KNN向量检索
            List<Long> postIds = vectorStoreService.searchSimilarPosts(userVector, size);

            if (postIds.isEmpty()) {
                log.debug("向量召回无结果: userId={}", userId);
                return new ArrayList<>();
            }

            // 调用PostDao推荐专用方法：按ID批量查询且过滤正常状态
            List<PostEntity> posts = postDao.listByIdsAndStatus(postIds, PostStatusEnum.NORMAL.getValue());

            return posts.stream()
                    .map(post -> PostCandidate.builder()
                            .post(post)
                            .recallType(PostCandidate.RecallType.VECTOR)
                            .recallScore(1.0)
                            .recallReason("基于用户兴趣向量匹配")
                            .build())
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("向量召回失败: userId={}, size={}", userId, size, e);
            return new ArrayList<>();
        }
    }

    /**
     * 好友动态召回
     * 推荐好友最近7天发布的帖子
     *
     * @param userId 用户ID
     * @param size   召回数量
     * @return 候选列表
     */
    private List<PostCandidate> recallByFriends(Long userId, int size) {
        if (size <= 0) {
            return new ArrayList<>();
        }

        try {
            // 获取好友列表
            List<FriendshipEntity> friendships = friendshipDao.getFriendList(userId);

            if (friendships == null || friendships.isEmpty()) {
                log.debug("用户无好友: userId={}", userId);
                return new ArrayList<>();
            }

            List<Long> friendIds = friendships.stream()
                    .map(FriendshipEntity::getFriendId)
                    .collect(Collectors.toList());

            // 调用PostDao推荐专用方法：查询好友最近7天的帖子
            LocalDateTime startTime = LocalDateTime.now().minusDays(7);
            List<PostEntity> posts = postDao.listRecentByUserIds(friendIds, startTime, size);

            return posts.stream()
                    .map(post -> PostCandidate.builder()
                            .post(post)
                            .recallType(PostCandidate.RecallType.FRIEND)
                            .recallScore(0.9)
                            .recallReason("好友发布的动态")
                            .build())
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("好友召回失败: userId={}, size={}", userId, size, e);
            return new ArrayList<>();
        }
    }

    /**
     * 热门内容召回
     * 优先读Redis缓存热门列表，缓存未命中时从数据库查询后回写
     *
     * @param size 召回数量
     * @return 候选列表
     */
    private List<PostCandidate> recallByHot(int size) {
        if (size <= 0) {
            return new ArrayList<>();
        }

        try {
            // 先从Redis缓存读取热门帖子ID列表
            List<Long> hotPostIds = getHotPostIdsFromCache(size);

            if (hotPostIds.isEmpty()) {
                // 缓存未命中，调用PostDao推荐专用方法（DB层计算热度避免内存排序）
                hotPostIds = queryHotPostsFromDB(size);
                // 回写Redis缓存（1小时有效）
                cacheHotPostIds(hotPostIds);
            }

            if (hotPostIds.isEmpty()) {
                return new ArrayList<>();
            }

            // 调用PostDao推荐专用方法：按ID批量查询且过滤正常状态
            List<PostEntity> posts = postDao.listByIdsAndStatus(hotPostIds, PostStatusEnum.NORMAL.getValue());

            return posts.stream()
                    .map(post -> PostCandidate.builder()
                            .post(post)
                            .recallType(PostCandidate.RecallType.HOT)
                            .recallScore(calculateHotScore(post))
                            .recallReason("热门内容")
                            .build())
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("热门召回失败: size={}", size, e);
            return new ArrayList<>();
        }
    }

    /**
     * 标签召回
     * 根据用户Top5兴趣标签查询匹配帖子
     *
     * @param userId 用户ID
     * @param size   召回数量
     * @return 候选列表
     */
    private List<PostCandidate> recallByTags(Long userId, int size) {
        if (size <= 0) {
            return new ArrayList<>();
        }

        try {
            // 获取用户标签偏好（走Redis缓存）
            Map<String, Double> tagPreferences = userProfileService.buildUserTagPreferences(userId);

            if (tagPreferences.isEmpty()) {
                log.debug("用户无标签偏好: userId={}", userId);
                return new ArrayList<>();
            }

            // 取权重最高的Top5标签
            List<String> topTags = tagPreferences.entrySet().stream()
                    .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                    .limit(5)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            // 调用PostDao推荐专用方法：按标签查询最近7天的帖子
            LocalDateTime startTime = LocalDateTime.now().minusDays(7);
            int limitPerTag = size / topTags.size() + 1;

            List<PostEntity> posts = new ArrayList<>();
            for (String tag : topTags) {
                // 每个标签单独查询（PostDao层使用JSON_CONTAINS）
                posts.addAll(postDao.listByTagAndStatus(tag, startTime, limitPerTag));
            }

            // 去重并限制总数量
            posts = posts.stream().distinct().limit(size).collect(Collectors.toList());

            return posts.stream()
                    .map(post -> PostCandidate.builder()
                            .post(post)
                            .recallType(PostCandidate.RecallType.TAG)
                            .recallScore(0.7)
                            .recallReason("基于标签兴趣匹配")
                            .build())
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("标签召回失败: userId={}, size={}", userId, size, e);
            return new ArrayList<>();
        }
    }

    /**
     * 从Redis缓存获取热门帖子ID列表
     *
     * @param size 需要的数量
     * @return 帖子ID列表，缓存未命中返回空列表
     */
    private List<Long> getHotPostIdsFromCache(int size) {
        try {
            // 使用CacheConstants统一管理缓存键
            String cacheKey = CacheConstants.HOT_POSTS_CACHE_KEY;
            List<Object> cachedIds = redisClient.range(cacheKey, 0, size - 1);

            if (cachedIds != null && !cachedIds.isEmpty()) {
                return cachedIds.stream()
                        .map(obj -> Long.valueOf(obj.toString()))
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            log.error("从缓存获取热门帖子失败", e);
        }
        return new ArrayList<>();
    }

    /**
     * 从数据库查询热门帖子ID列表
     * 调用PostDao推荐专用方法，DB层计算热度，避免全量加载后内存排序
     *
     * @param size 数量
     * @return 帖子ID列表
     */
    private List<Long> queryHotPostsFromDB(int size) {
        try {
            LocalDateTime startTime = LocalDateTime.now().minusDays(7);
            // 调用PostDao已有的listHotPostIds方法（DB层计算 like_count + comment_count*2 + share_count*3）
            return postDao.listHotPostIds(startTime, size);
        } catch (Exception e) {
            log.error("从数据库查询热门帖子失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * 缓存热门帖子ID列表（1小时有效）
     *
     * @param postIds 帖子ID列表
     */
    private void cacheHotPostIds(List<Long> postIds) {
        if (postIds == null || postIds.isEmpty()) {
            return;
        }

        try {
            String cacheKey = CacheConstants.HOT_POSTS_CACHE_KEY;
            redisClient.delete(cacheKey);
            List<Object> objectList = new ArrayList<>(postIds);
            // 写入Redis List，设置1小时过期
            redisClient.rightPushAll(cacheKey, objectList, CacheConstants.ExpireTime.HOT_POSTS_EXPIRE);
            log.debug("缓存热门帖子ID成功: count={}", postIds.size());
        } catch (Exception e) {
            log.error("缓存热门帖子ID失败", e);
        }
    }

    /**
     * 计算帖子热度分（用于热门召回的候选得分）
     * 热度分 = 点赞数 + 评论数×2 + 分享数×3
     *
     * @param post 帖子
     * @return 热度分
     */
    private double calculateHotScore(PostEntity post) {
        if (post == null) {
            return 0.0;
        }
        int likeCount    = post.getLikeCount() != null ? post.getLikeCount() : 0;
        int commentCount = post.getCommentCount() != null ? post.getCommentCount() : 0;
        int shareCount   = post.getShareCount() != null ? post.getShareCount() : 0;

        return likeCount + commentCount * 2.0 + shareCount * 3.0;
    }
}
