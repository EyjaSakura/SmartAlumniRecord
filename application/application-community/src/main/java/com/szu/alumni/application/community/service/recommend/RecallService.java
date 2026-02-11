package com.szu.alumni.application.community.service.recommend;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.recommend.PostCandidate;
import com.szu.alumni.component.common.entity.friend.FriendshipEntity;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.repository.dao.friend.FriendshipDao;
import com.szu.alumni.component.repository.dao.post.PostDao;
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
 * 实现5路并行召回策略
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecallService {

    private final VectorStoreService vectorStoreService;
    private final UserProfileService userProfileService;
    private final PostDao postDao;
    private final FriendshipDao friendshipDao;
    private final RedisClient redisClient;

    // 召回比例配置
    private static final double VECTOR_RATIO = 0.40;   // 向量召回 40%
    private static final double FRIEND_RATIO = 0.25;   // 好友动态召回 25%
    private static final double HOT_RATIO = 0.20;      // 热门召回 20%
    private static final double TAG_RATIO = 0.10;      // 标签召回 10%
    private static final double CLASS_RATIO = 0.05;    // 班级召回 5%

    /**
     * 多路召回编排
     * 并行执行5路召回策略
     * 
     * @param userId 用户ID
     * @param totalSize 总召回数量
     * @return 候选帖子列表（去重后）
     */
    public List<PostCandidate> recallPosts(Long userId, int totalSize) {
        if (userId == null || totalSize <= 0) {
            log.warn("参数无效: userId={}, totalSize={}", userId, totalSize);
            return new ArrayList<>();
        }

        log.info("开始多路召回: userId={}, totalSize={}", userId, totalSize);
        long startTime = System.currentTimeMillis();

        // 使用线程安全的Set来存储候选帖子（自动去重）
        Set<PostCandidate> candidates = ConcurrentHashMap.newKeySet();

        // 计算各路召回数量
        int vectorSize = (int) (totalSize * VECTOR_RATIO);
        int friendSize = (int) (totalSize * FRIEND_RATIO);
        int hotSize = (int) (totalSize * HOT_RATIO);
        int tagSize = (int) (totalSize * TAG_RATIO);
        int classSize = (int) (totalSize * CLASS_RATIO);

        // 并行执行多路召回
        CompletableFuture<Void> vectorRecall = CompletableFuture.runAsync(() -> {
            try {
                List<PostCandidate> result = recallByVector(userId, vectorSize);
                candidates.addAll(result);
                log.debug("向量召回完成: size={}", result.size());
            } catch (Exception e) {
                log.error("向量召回失败: userId={}", userId, e);
            }
        });

        CompletableFuture<Void> friendRecall = CompletableFuture.runAsync(() -> {
            try {
                List<PostCandidate> result = recallByFriends(userId, friendSize);
                candidates.addAll(result);
                log.debug("好友召回完成: size={}", result.size());
            } catch (Exception e) {
                log.error("好友召回失败: userId={}", userId, e);
            }
        });

        CompletableFuture<Void> hotRecall = CompletableFuture.runAsync(() -> {
            try {
                List<PostCandidate> result = recallByHot(hotSize);
                candidates.addAll(result);
                log.debug("热门召回完成: size={}", result.size());
            } catch (Exception e) {
                log.error("热门召回失败", e);
            }
        });

        CompletableFuture<Void> tagRecall = CompletableFuture.runAsync(() -> {
            try {
                List<PostCandidate> result = recallByTags(userId, tagSize);
                candidates.addAll(result);
                log.debug("标签召回完成: size={}", result.size());
            } catch (Exception e) {
                log.error("标签召回失败: userId={}", userId, e);
            }
        });

        CompletableFuture<Void> classRecall = CompletableFuture.runAsync(() -> {
            try {
                List<PostCandidate> result = recallByClass(userId, classSize);
                candidates.addAll(result);
                log.debug("班级召回完成: size={}", result.size());
            } catch (Exception e) {
                log.error("班级召回失败: userId={}", userId, e);
            }
        });

        // 等待所有召回完成
        CompletableFuture.allOf(vectorRecall, friendRecall, hotRecall, tagRecall, classRecall)
            .join();

        long costTime = System.currentTimeMillis() - startTime;
        log.info("多路召回完成: userId={}, candidateCount={}, costTime={}ms", 
            userId, candidates.size(), costTime);

        return new ArrayList<>(candidates);
    }

    /**
     * 向量召回
     * 基于用户兴趣向量进行KNN检索
     * 
     * @param userId 用户ID
     * @param size 召回数量
     * @return 候选列表
     */
    private List<PostCandidate> recallByVector(Long userId, int size) {
        if (size <= 0) {
            return new ArrayList<>();
        }

        try {
            // 1. 获取用户兴趣向量
            float[] userVector = userProfileService.buildUserInterestVector(userId);

            // 2. RedisStack向量检索
            List<Long> postIds = vectorStoreService.searchSimilarPosts(userVector, size);

            if (postIds.isEmpty()) {
                log.debug("向量召回无结果: userId={}", userId);
                return new ArrayList<>();
            }

            // 3. 批量加载帖子信息
            LambdaQueryWrapper<PostEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(PostEntity::getId, postIds)
                   .eq(PostEntity::getStatus, PostStatusEnum.NORMAL.getValue());

            List<PostEntity> posts = postDao.list(wrapper);

            // 4. 构建候选对象
            return posts.stream()
                .map(post -> PostCandidate.builder()
                    .post(post)
                    .recallType(PostCandidate.RecallType.VECTOR)
                    .recallScore(1.0)  // 向量相似度已在Redis计算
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
     * 推荐好友最近发布的帖子
     * 
     * @param userId 用户ID
     * @param size 召回数量
     * @return 候选列表
     */
    private List<PostCandidate> recallByFriends(Long userId, int size) {
        if (size <= 0) {
            return new ArrayList<>();
        }

        try {
            // 1. 获取好友列表
            List<FriendshipEntity> friendships = friendshipDao.getFriendList(userId);
            
            if (friendships == null || friendships.isEmpty()) {
                log.debug("用户无好友: userId={}", userId);
                return new ArrayList<>();
            }

            // 提取好友ID列表
            List<Long> friendIds = friendships.stream()
                .map(FriendshipEntity::getFriendId)
                .collect(Collectors.toList());

            // 2. 查询好友最近7天发布的帖子
            LocalDateTime startTime = LocalDateTime.now().minusDays(7);
            
            LambdaQueryWrapper<PostEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(PostEntity::getUserId, friendIds)
                   .eq(PostEntity::getStatus, PostStatusEnum.NORMAL.getValue())
                   .ge(PostEntity::getCreateTime, startTime)
                   .orderByDesc(PostEntity::getCreateTime)
                   .last("LIMIT " + size);

            List<PostEntity> posts = postDao.list(wrapper);

            // 3. 构建候选对象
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
     * 推荐热门帖子
     * 
     * @param size 召回数量
     * @return 候选列表
     */
    private List<PostCandidate> recallByHot(int size) {
        if (size <= 0) {
            return new ArrayList<>();
        }

        try {
            // 从Redis缓存获取热门帖子列表
            List<Long> hotPostIds = getHotPostIdsFromCache(size);

            if (hotPostIds.isEmpty()) {
                // 缓存未命中，从数据库查询
                hotPostIds = queryHotPostsFromDB(size);
                
                // 回写缓存
                cacheHotPostIds(hotPostIds);
            }

            if (hotPostIds.isEmpty()) {
                return new ArrayList<>();
            }

            // 批量查询帖子
            LambdaQueryWrapper<PostEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.in(PostEntity::getId, hotPostIds)
                   .eq(PostEntity::getStatus, PostStatusEnum.NORMAL.getValue());

            List<PostEntity> posts = postDao.list(wrapper);

            // 构建候选对象，并计算热度分
            return posts.stream()
                .map(post -> {
                    double hotScore = calculateHotScore(post);
                    return PostCandidate.builder()
                        .post(post)
                        .recallType(PostCandidate.RecallType.HOT)
                        .recallScore(hotScore)
                        .recallReason("热门内容")
                        .build();
                })
                .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("热门召回失败: size={}", size, e);
            return new ArrayList<>();
        }
    }

    /**
     * 标签召回
     * 基于用户标签偏好推荐
     * 
     * @param userId 用户ID
     * @param size 召回数量
     * @return 候选列表
     */
    private List<PostCandidate> recallByTags(Long userId, int size) {
        if (size <= 0) {
            return new ArrayList<>();
        }

        try {
            // 1. 获取用户标签偏好
            Map<String, Double> tagPreferences = userProfileService.buildUserTagPreferences(userId);

            if (tagPreferences.isEmpty()) {
                log.debug("用户无标签偏好: userId={}", userId);
                return new ArrayList<>();
            }

            // 2. 取Top5标签
            List<String> topTags = tagPreferences.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

            // 3. 查询包含这些标签的帖子（最近7天）
            LocalDateTime startTime = LocalDateTime.now().minusDays(7);
            
            // 注意：由于tags是JSON字段，这里使用模糊查询
            // 实际生产环境建议使用ElasticSearch进行标签检索
            List<PostEntity> posts = new ArrayList<>();
            for (String tag : topTags) {
                LambdaQueryWrapper<PostEntity> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(PostEntity::getStatus, PostStatusEnum.NORMAL.getValue())
                       .ge(PostEntity::getCreateTime, startTime)
                       .apply("JSON_CONTAINS(tags, JSON_QUOTE({0}))", tag)
                       .orderByDesc(PostEntity::getCreateTime)
                       .last("LIMIT " + (size / topTags.size() + 1));
                
                posts.addAll(postDao.list(wrapper));
            }

            // 4. 去重并限制数量
            posts = posts.stream()
                .distinct()
                .limit(size)
                .collect(Collectors.toList());

            // 5. 构建候选对象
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
     * 同班级召回
     * 推荐同班级用户的帖子
     * 
     * @param userId 用户ID
     * @param size 召回数量
     * @return 候选列表
     */
    private List<PostCandidate> recallByClass(Long userId, int size) {
        if (size <= 0) {
            return new ArrayList<>();
        }

        try {
            // 注意：这里需要先获取用户的班级ID
            // 由于UserEntity不在当前导入中，这里简化处理
            // 实际应该通过UserDao查询用户的classId
            
            // 暂时返回空列表，待集成UserDao后完善
            log.debug("班级召回暂未实现: userId={}", userId);
            return new ArrayList<>();

            // TODO: 完整实现
            // 1. 查询用户的班级ID
            // 2. 查询同班级其他用户的帖子
            // 3. 构建候选对象

        } catch (Exception e) {
            log.error("班级召回失败: userId={}, size={}", userId, size, e);
            return new ArrayList<>();
        }
    }

    /**
     * 从缓存获取热门帖子ID
     * 
     * @param size 数量
     * @return 帖子ID列表
     */
    private List<Long> getHotPostIdsFromCache(int size) {
        try {
            // 使用CacheConstants获取缓存键
            String cacheKey = CacheConstants.HOT_POSTS_CACHE_KEY;
            // 调用RedisClient获取List范围数据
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
     * 从数据库查询热门帖子
     * 
     * @param size 数量
     * @return 帖子ID列表
     */
    private List<Long> queryHotPostsFromDB(int size) {
        try {
            // 查询最近7天的帖子，按热度分排序
            LocalDateTime startTime = LocalDateTime.now().minusDays(7);
            
            LambdaQueryWrapper<PostEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PostEntity::getStatus, PostStatusEnum.NORMAL.getValue())
                   .ge(PostEntity::getCreateTime, startTime);

            // 先查询所有符合条件的帖子
            List<PostEntity> posts = postDao.list(wrapper);

            // 在内存中按热度分降序排序，取前size条
            // 原因：calculateHotScore是Java方法，不能作为LambdaQueryWrapper的orderByDesc参数
            return posts.stream()
                .sorted((a, b) -> Double.compare(calculateHotScore(b), calculateHotScore(a)))
                .limit(size)
                .map(PostEntity::getId)
                .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("从数据库查询热门帖子失败", e);
            return new ArrayList<>();
        }
    }

    /**
     * 缓存热门帖子ID
     * 
     * @param postIds 帖子ID列表
     */
    private void cacheHotPostIds(List<Long> postIds) {
        if (postIds == null || postIds.isEmpty()) {
            return;
        }

        try {
            // 使用CacheConstants获取缓存键
            String cacheKey = CacheConstants.HOT_POSTS_CACHE_KEY;
            
            // 删除旧缓存
            redisClient.delete(cacheKey);
            
            // 将Long转换为Object列表
            List<Object> objectList = new ArrayList<>(postIds);
            
            // 写入新缓存并设置过期时间（使用CacheConstants中的过期时间）
            redisClient.rightPushAll(cacheKey, objectList, CacheConstants.ExpireTime.HOT_POSTS_EXPIRE);
            
            log.debug("缓存热门帖子ID成功: count={}", postIds.size());

        } catch (Exception e) {
            log.error("缓存热门帖子ID失败", e);
        }
    }

    /**
     * 计算帖子热度分
     * 热度分 = 点赞数 + 评论数*2 + 分享数*3
     * 
     * @param post 帖子
     * @return 热度分
     */
    private double calculateHotScore(PostEntity post) {
        if (post == null) {
            return 0.0;
        }

        int likeCount = post.getLikeCount() != null ? post.getLikeCount() : 0;
        int commentCount = post.getCommentCount() != null ? post.getCommentCount() : 0;
        int shareCount = post.getShareCount() != null ? post.getShareCount() : 0;

        return likeCount + commentCount * 2.0 + shareCount * 3.0;
    }
}
