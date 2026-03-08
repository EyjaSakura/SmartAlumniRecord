package com.szu.alumni.application.community.service.recommend;

import com.fasterxml.jackson.core.type.TypeReference;
import com.szu.alumni.application.community.config.RedisVectorConfig;
import com.szu.alumni.application.community.util.VectorUtil;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.template.CacheAsyncHelper;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.entity.recommend.UserBehaviorEntity;
import com.szu.alumni.component.common.entity.recommend.UserProfileEntity;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.recommend.UserBehaviorDao;
import com.szu.alumni.component.repository.dao.recommend.UserProfileDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户画像服务
 * 负责构建和维护用户的兴趣向量和偏好标签
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserBehaviorDao userBehaviorDao;
    private final UserProfileDao userProfileDao;
    private final PostDao postDao;
    private final VectorStoreService vectorStoreService;
    private final RedisClient redisClient;
    private final CacheAsyncHelper cacheAsyncHelper;

    // 行为权重配置：不同行为对用户兴趣的影响程度
    private static final Map<String, Double> ACTION_WEIGHTS = new HashMap<>();

    static {
        ACTION_WEIGHTS.put(UserBehaviorEntity.ActionType.PUBLISH, 5.0);  // 发布权重最高，说明最感兴趣
        ACTION_WEIGHTS.put(UserBehaviorEntity.ActionType.COMMENT, 3.0);  // 评论
        ACTION_WEIGHTS.put(UserBehaviorEntity.ActionType.LIKE, 2.0);     // 点赞
        ACTION_WEIGHTS.put(UserBehaviorEntity.ActionType.SHARE, 2.5);    // 分享
        ACTION_WEIGHTS.put(UserBehaviorEntity.ActionType.VIEW, 0.5);     // 浏览权重最低
    }

    /**
     * 构建用户兴趣向量
     * 基于用户最近30天的行为记录，加权平均计算512维向量
     * 优先读Redis缓存（1小时有效），缓存未命中则重新计算
     *
     * @param userId 用户ID
     * @return 用户兴趣向量（512维），用户无行为时返回零向量
     */
    public float[] buildUserInterestVector(Long userId) {
        if (userId == null) {
            log.warn("用户ID为空，返回零向量");
            return VectorUtil.zeros(RedisVectorConfig.getVectorDim());
        }

        // 先查Redis缓存，避免重复计算
        String cacheKey = CacheConstants.getUserProfileVectorKey(userId);
        float[] cached = redisClient.get(cacheKey, float[].class);
        if (cached != null) {
            return cached;
        }

        try {
            // 调用UserBehaviorDao查询最近30天的行为记录（只看帖子行为）
            LocalDateTime startTime = LocalDateTime.now().minusDays(30);
            List<UserBehaviorEntity> behaviors = userBehaviorDao.listRecentByUserId(userId, startTime);

            // 只保留针对帖子的行为
            behaviors = behaviors.stream()
                    .filter(b -> UserBehaviorEntity.TargetType.POST.equals(b.getTargetType()))
                    .collect(Collectors.toList());

            if (behaviors.isEmpty()) {
                log.info("用户无帖子行为记录，返回零向量: userId={}", userId);
                return VectorUtil.zeros(RedisVectorConfig.getVectorDim());
            }

            // 收集帖子向量和对应权重
            Map<Long, float[]> postVectors = new HashMap<>();
            Map<Long, Double> postWeights = new HashMap<>();

            for (UserBehaviorEntity behavior : behaviors) {
                Long postId = behavior.getTargetId();

                // 每个帖子只获取一次向量
                if (!postVectors.containsKey(postId)) {
                    float[] postVector = vectorStoreService.getPostVector(postId);
                    if (postVector != null) {
                        postVectors.put(postId, postVector);
                    }
                }

                // 同一帖子的多次行为权重累加
                double weight = getActionWeight(behavior.getActionType());
                postWeights.merge(postId, weight, Double::sum);
            }

            if (postVectors.isEmpty()) {
                log.info("用户行为对应的帖子向量不存在，返回零向量: userId={}", userId);
                return VectorUtil.zeros(RedisVectorConfig.getVectorDim());
            }

            // 计算加权平均向量
            float[] userVector = new float[RedisVectorConfig.getVectorDim()];
            double totalWeight = 0.0;

            for (Map.Entry<Long, float[]> entry : postVectors.entrySet()) {
                Long postId = entry.getKey();
                float[] postVec = entry.getValue();
                double weight = postWeights.getOrDefault(postId, 1.0);

                for (int i = 0; i < userVector.length; i++) {
                    userVector[i] += postVec[i] * weight;
                }
                totalWeight += weight;
            }

            // 加权平均归一化
            if (totalWeight > 0) {
                for (int i = 0; i < userVector.length; i++) {
                    userVector[i] /= totalWeight;
                }
            }

            // L2归一化
            userVector = VectorUtil.normalize(userVector);

            // 写入Redis缓存（1小时有效）
            redisClient.set(cacheKey, userVector, CacheConstants.ExpireTime.USER_PROFILE_EXPIRE);

            log.info("构建用户兴趣向量成功: userId={}, behaviorCount={}, postCount={}",
                    userId, behaviors.size(), postVectors.size());

            return userVector;

        } catch (Exception e) {
            log.error("构建用户兴趣向量失败: userId={}", userId, e);
            return VectorUtil.zeros(RedisVectorConfig.getVectorDim());
        }
    }

    /**
     * 构建用户标签偏好
     * 从用户点赞、评论、发布的帖子中提取标签并加权统计
     * 优先读Redis缓存（1小时有效），缓存未命中则重新计算
     *
     * @param userId 用户ID
     * @return 标签偏好字典 {"篮球": 0.8, "编程": 0.6, ...}（最大值归一化）
     */
    public Map<String, Double> buildUserTagPreferences(Long userId) {
        if (userId == null) {
            return new HashMap<>();
        }

        // 先查Redis缓存
        String cacheKey = CacheConstants.getUserProfileTagsKey(userId);
        Map<String, Double> cached = redisClient.get(cacheKey, new TypeReference<>() {});
        if (cached != null) {
            return cached;
        }

        try {
            // 只取PUBLISH/LIKE/COMMENT三种行为来推断标签偏好
            LocalDateTime startTime = LocalDateTime.now().minusDays(30);
            List<String> actionTypes = List.of(
                    UserBehaviorEntity.ActionType.PUBLISH,
                    UserBehaviorEntity.ActionType.LIKE,
                    UserBehaviorEntity.ActionType.COMMENT);
            // 调用UserBehaviorDao查询指定类型的行为记录
            List<UserBehaviorEntity> behaviors = userBehaviorDao.listByUserIdAndActionTypes(userId, actionTypes, startTime);

            // 只保留帖子行为
            behaviors = behaviors.stream()
                    .filter(b -> UserBehaviorEntity.TargetType.POST.equals(b.getTargetType()))
                    .collect(Collectors.toList());

            Set<Long> postIds = behaviors.stream()
                    .map(UserBehaviorEntity::getTargetId)
                    .collect(Collectors.toSet());

            if (postIds.isEmpty()) {
                return new HashMap<>();
            }

            // 批量查询帖子
            List<PostEntity> posts = postDao.listByIds(postIds);

            // 按帖子行为权重累加标签权重
            Map<String, Double> tagWeights = new HashMap<>();
            for (PostEntity post : posts) {
                if (post.getTags() == null || post.getTags().isEmpty()) {
                    continue;
                }

                // 计算该帖子的总行为权重
                double postWeight = behaviors.stream()
                        .filter(b -> b.getTargetId().equals(post.getId()))
                        .mapToDouble(b -> getActionWeight(b.getActionType()))
                        .sum();

                // 累加标签权重
                for (String tag : post.getTags()) {
                    tagWeights.merge(tag, postWeight, Double::sum);
                }
            }

            // 最大值归一化到 [0, 1]
            double maxWeight = tagWeights.values().stream().max(Double::compare).orElse(1.0);
            if (maxWeight > 0) {
                tagWeights.replaceAll((tag, w) -> w / maxWeight);
            }

            // 写入Redis缓存（1小时有效）
            redisClient.set(cacheKey, tagWeights, CacheConstants.ExpireTime.USER_PROFILE_EXPIRE);

            log.info("构建用户标签偏好成功: userId={}, tagCount={}", userId, tagWeights.size());
            return tagWeights;

        } catch (Exception e) {
            log.error("构建用户标签偏好失败: userId={}", userId, e);
            return new HashMap<>();
        }
    }

    /**
     * 构建用户帖子类型偏好
     * 统计用户行为中各类型帖子的占比
     * 优先读Redis缓存（1小时有效），缓存未命中则重新计算
     *
     * @param userId 用户ID
     * @return 帖子类型偏好 {"NORMAL": 0.7, "CLASS": 0.3}（总和归一化）
     */
    public Map<String, Double> buildPostTypePreferences(Long userId) {
        if (userId == null) {
            return new HashMap<>();
        }

        // 先查Redis缓存
        String cacheKey = CacheConstants.getUserProfilePostTypeKey(userId);
        Map<String, Double> cached = redisClient.get(cacheKey, new TypeReference<>() {});
        if (cached != null) {
            return cached;
        }

        try {
            // 调用UserBehaviorDao查询最近30天所有帖子行为
            LocalDateTime startTime = LocalDateTime.now().minusDays(30);
            List<UserBehaviorEntity> behaviors = userBehaviorDao.listRecentByUserId(userId, startTime);

            // 只保留帖子行为
            behaviors = behaviors.stream()
                    .filter(b -> UserBehaviorEntity.TargetType.POST.equals(b.getTargetType()))
                    .collect(Collectors.toList());

            Set<Long> postIds = behaviors.stream()
                    .map(UserBehaviorEntity::getTargetId)
                    .collect(Collectors.toSet());

            if (postIds.isEmpty()) {
                return new HashMap<>();
            }

            // 批量查询帖子
            List<PostEntity> posts = postDao.listByIds(postIds);

            // 统计各类型帖子的行为权重总和
            Map<String, Double> typeWeights = new HashMap<>();
            for (PostEntity post : posts) {
                String postType = post.getPostType();
                if (postType == null) {
                    continue;
                }

                double postWeight = behaviors.stream()
                        .filter(b -> b.getTargetId().equals(post.getId()))
                        .mapToDouble(b -> getActionWeight(b.getActionType()))
                        .sum();

                typeWeights.merge(postType, postWeight, Double::sum);
            }

            // 总和归一化
            double totalWeight = typeWeights.values().stream().mapToDouble(Double::doubleValue).sum();
            if (totalWeight > 0) {
                typeWeights.replaceAll((type, w) -> w / totalWeight);
            }

            // 写入Redis缓存（1小时有效）
            redisClient.set(cacheKey, typeWeights, CacheConstants.ExpireTime.USER_PROFILE_EXPIRE);

            log.info("构建用户帖子类型偏好成功: userId={}, typeCount={}", userId, typeWeights.size());
            return typeWeights;

        } catch (Exception e) {
            log.error("构建用户帖子类型偏好失败: userId={}", userId, e);
            return new HashMap<>();
        }
    }

    /**
     * 保存用户画像到数据库，并同步更新RedisStack向量
     *
     * @param userId 用户ID
     * @return 是否成功
     */
    public boolean saveUserProfile(Long userId) {
        if (userId == null) {
            return false;
        }

        try {
            // 构建标签偏好和类型偏好（会走缓存）
            Map<String, Double> tagPreferences = buildUserTagPreferences(userId);
            Map<String, Double> postTypePreferences = buildPostTypePreferences(userId);

            // 构建用户向量并更新到RedisStack
            float[] userVector = buildUserInterestVector(userId);
            String vectorKey = CacheConstants.getUserVectorKey(userId);
            vectorStoreService.updateUserVector(userId, userVector);

            // 保存或更新MySQL画像记录
            UserProfileEntity profile = userProfileDao.getByUserId(userId);
            if (profile == null) {
                profile = UserProfileEntity.builder()
                        .userId(userId)
                        .tagPreferences(tagPreferences)
                        .postTypePreferences(postTypePreferences)
                        .interestVectorKey(vectorKey)
                        .activeDays(0)
                        .lastActiveTime(LocalDateTime.now())
                        .build();
                userProfileDao.save(profile);
            } else {
                profile.setTagPreferences(tagPreferences);
                profile.setPostTypePreferences(postTypePreferences);
                profile.setInterestVectorKey(vectorKey);
                profile.setLastActiveTime(LocalDateTime.now());
                userProfileDao.updateById(profile);
            }

            log.info("保存用户画像成功: userId={}", userId);
            return true;

        } catch (Exception e) {
            log.error("保存用户画像失败: userId={}", userId, e);
            return false;
        }
    }

    /**
     * 刷新用户画像
     * 清除Redis缓存后重新计算并保存画像，由CacheAsyncHelper异步调用
     *
     * @param userId 用户ID
     */
    public void refreshUserProfile(Long userId) {
        if (userId == null) {
            return;
        }

        try {
            log.info("开始刷新用户画像: userId={}", userId);

            // 清除画像相关Redis缓存，确保下次获取时重新计算
            clearUserProfileCache(userId);

            // 重新计算并保存画像
            saveUserProfile(userId);

            log.info("用户画像刷新成功: userId={}", userId);

        } catch (Exception e) {
            log.error("用户画像刷新失败: userId={}", userId, e);
        }
    }

    /**
     * 异步刷新用户画像（通过CacheAsyncHelper提交任务，使用cacheAsyncExecutor线程池）
     *
     * @param userId 用户ID
     */
    public void refreshUserProfileAsync(Long userId) {
        if (userId == null) {
            return;
        }
        // 使用CacheAsyncHelper提交异步任务，避免@Async自调用代理失效问题
        cacheAsyncHelper.execute(() -> refreshUserProfile(userId));
    }

    /**
     * 清除用户画像相关的Redis缓存
     * 用户行为变化时调用，确保下次推荐使用最新画像
     *
     * @param userId 用户ID
     */
    public void clearUserProfileCache(Long userId) {
        if (userId == null) {
            return;
        }
        // 清除兴趣向量缓存
        redisClient.delete(CacheConstants.getUserProfileVectorKey(userId));
        // 清除标签偏好缓存
        redisClient.delete(CacheConstants.getUserProfileTagsKey(userId));
        // 清除帖子类型偏好缓存
        redisClient.delete(CacheConstants.getUserProfilePostTypeKey(userId));
    }

    /**
     * 更新用户活跃信息
     *
     * @param userId 用户ID
     */
    public void updateActiveInfo(Long userId) {
        if (userId == null) {
            return;
        }

        try {
            userProfileDao.updateActiveInfo(userId);
        } catch (Exception e) {
            log.error("更新用户活跃信息失败: userId={}", userId, e);
        }
    }

    /**
     * 获取用户画像实体
     *
     * @param userId 用户ID
     * @return 用户画像实体
     */
    public UserProfileEntity getUserProfile(Long userId) {
        if (userId == null) {
            return null;
        }
        return userProfileDao.getByUserId(userId);
    }

    /**
     * 获取行为权重
     *
     * @param actionType 行为类型
     * @return 权重值
     */
    private double getActionWeight(String actionType) {
        return ACTION_WEIGHTS.getOrDefault(actionType, 1.0);
    }
}
