package com.szu.alumni.application.community.service.recommend;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.szu.alumni.application.community.config.RedisVectorConfig;
import com.szu.alumni.application.community.util.VectorUtil;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.entity.recommend.UserBehaviorEntity;
import com.szu.alumni.component.common.entity.recommend.UserProfileEntity;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.recommend.UserBehaviorDao;
import com.szu.alumni.component.repository.dao.recommend.UserProfileDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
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

    // 行为权重配置
    private static final Map<String, Double> ACTION_WEIGHTS = new HashMap<>();
    
    static {
        ACTION_WEIGHTS.put(UserBehaviorEntity.ActionType.PUBLISH, 5.0);  // 发布权重最高
        ACTION_WEIGHTS.put(UserBehaviorEntity.ActionType.COMMENT, 3.0);  // 评论
        ACTION_WEIGHTS.put(UserBehaviorEntity.ActionType.LIKE, 2.0);     // 点赞
        ACTION_WEIGHTS.put(UserBehaviorEntity.ActionType.SHARE, 2.5);    // 分享
        ACTION_WEIGHTS.put(UserBehaviorEntity.ActionType.VIEW, 0.5);     // 浏览
    }

    /**
     * 构建用户兴趣向量
     * 基于用户最近30天的行为记录，加权平均计算
     * 
     * @param userId 用户ID
     * @return 用户兴趣向量（512维）
     */
    @Cacheable(value = "user:profile:vector", key = "#userId", unless = "#result == null")
    public float[] buildUserInterestVector(Long userId) {
        if (userId == null) {
            log.warn("用户ID为空，返回零向量");
            return VectorUtil.zeros(RedisVectorConfig.getVectorDim());
        }

        try {
            // 1. 查询用户最近30天的行为记录
            LocalDateTime startTime = LocalDateTime.now().minusDays(30);
            LambdaQueryWrapper<UserBehaviorEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserBehaviorEntity::getUserId, userId)
                   .ge(UserBehaviorEntity::getCreateTime, startTime)
                   .in(UserBehaviorEntity::getTargetType, UserBehaviorEntity.TargetType.POST)
                   .orderByDesc(UserBehaviorEntity::getCreateTime);
            
            List<UserBehaviorEntity> behaviors = userBehaviorDao.list(wrapper);

            if (behaviors.isEmpty()) {
                log.info("用户无行为记录，返回零向量: userId={}", userId);
                return VectorUtil.zeros(RedisVectorConfig.getVectorDim());
            }

            // 2. 收集帖子向量和权重
            Map<Long, float[]> postVectors = new HashMap<>();
            Map<Long, Double> postWeights = new HashMap<>();

            for (UserBehaviorEntity behavior : behaviors) {
                Long postId = behavior.getTargetId();
                
                // 获取帖子向量
                if (!postVectors.containsKey(postId)) {
                    float[] postVector = vectorStoreService.getPostVector(postId);
                    if (postVector != null) {
                        postVectors.put(postId, postVector);
                    }
                }

                // 累加权重（同一帖子可能有多次行为）
                double weight = getActionWeight(behavior.getActionType());
                postWeights.merge(postId, weight, Double::sum);
            }

            if (postVectors.isEmpty()) {
                log.info("用户行为对应的帖子向量不存在，返回零向量: userId={}", userId);
                return VectorUtil.zeros(RedisVectorConfig.getVectorDim());
            }

            // 3. 计算加权平均向量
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

            // 4. 归一化
            if (totalWeight > 0) {
                for (int i = 0; i < userVector.length; i++) {
                    userVector[i] /= totalWeight;
                }
            }

            // 5. L2归一化
            userVector = VectorUtil.normalize(userVector);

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
     * 从用户点赞、评论、发布的帖子中提取标签并计算权重
     * 
     * @param userId 用户ID
     * @return 标签偏好字典 {"篮球": 0.8, "编程": 0.6, ...}
     */
    @Cacheable(value = "user:profile:tags", key = "#userId", unless = "#result == null")
    public Map<String, Double> buildUserTagPreferences(Long userId) {
        if (userId == null) {
            return new HashMap<>();
        }

        try {
            Map<String, Double> tagWeights = new HashMap<>();

            // 1. 查询用户最近的行为记录
            LocalDateTime startTime = LocalDateTime.now().minusDays(30);
            LambdaQueryWrapper<UserBehaviorEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserBehaviorEntity::getUserId, userId)
                   .ge(UserBehaviorEntity::getCreateTime, startTime)
                   .in(UserBehaviorEntity::getTargetType, UserBehaviorEntity.TargetType.POST)
                   .in(UserBehaviorEntity::getActionType, 
                       UserBehaviorEntity.ActionType.PUBLISH,
                       UserBehaviorEntity.ActionType.LIKE,
                       UserBehaviorEntity.ActionType.COMMENT);

            List<UserBehaviorEntity> behaviors = userBehaviorDao.list(wrapper);

            // 2. 提取帖子ID
            Set<Long> postIds = behaviors.stream()
                .map(UserBehaviorEntity::getTargetId)
                .collect(Collectors.toSet());

            if (postIds.isEmpty()) {
                return new HashMap<>();
            }

            // 3. 批量查询帖子
            List<PostEntity> posts = postDao.listByIds(postIds);

            // 4. 统计标签权重
            for (PostEntity post : posts) {
                if (post.getTags() == null || post.getTags().isEmpty()) {
                    continue;
                }

                // 查找该帖子的行为
                List<UserBehaviorEntity> postBehaviors = behaviors.stream()
                    .filter(b -> b.getTargetId().equals(post.getId()))
                    .collect(Collectors.toList());

                // 计算该帖子的权重
                double postWeight = postBehaviors.stream()
                    .mapToDouble(b -> getActionWeight(b.getActionType()))
                    .sum();

                // 累加标签权重
                for (String tag : post.getTags()) {
                    tagWeights.merge(tag, postWeight, Double::sum);
                }
            }

            // 5. 归一化标签权重
            double maxWeight = tagWeights.values().stream()
                .max(Double::compare)
                .orElse(1.0);

            if (maxWeight > 0) {
                for (Map.Entry<String, Double> entry : tagWeights.entrySet()) {
                    tagWeights.put(entry.getKey(), entry.getValue() / maxWeight);
                }
            }

            log.info("构建用户标签偏好成功: userId={}, tagCount={}", userId, tagWeights.size());
            return tagWeights;

        } catch (Exception e) {
            log.error("构建用户标签偏好失败: userId={}", userId, e);
            return new HashMap<>();
        }
    }

    /**
     * 构建用户帖子类型偏好
     * 
     * @param userId 用户ID
     * @return 帖子类型偏好 {"NORMAL": 0.7, "CLASS": 0.3}
     */
    @Cacheable(value = "user:profile:postType", key = "#userId", unless = "#result == null")
    public Map<String, Double> buildPostTypePreferences(Long userId) {
        if (userId == null) {
            return new HashMap<>();
        }

        try {
            Map<String, Double> typeWeights = new HashMap<>();

            // 查询用户行为
            LocalDateTime startTime = LocalDateTime.now().minusDays(30);
            LambdaQueryWrapper<UserBehaviorEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserBehaviorEntity::getUserId, userId)
                   .ge(UserBehaviorEntity::getCreateTime, startTime)
                   .in(UserBehaviorEntity::getTargetType, UserBehaviorEntity.TargetType.POST);

            List<UserBehaviorEntity> behaviors = userBehaviorDao.list(wrapper);

            if (behaviors.isEmpty()) {
                return new HashMap<>();
            }

            // 提取帖子ID
            Set<Long> postIds = behaviors.stream()
                .map(UserBehaviorEntity::getTargetId)
                .collect(Collectors.toSet());

            // 批量查询帖子
            List<PostEntity> posts = postDao.listByIds(postIds);

            // 统计类型权重
            for (PostEntity post : posts) {
                String postType = post.getPostType();
                if (postType == null) {
                    continue;
                }

                // 查找该帖子的行为并计算权重
                double postWeight = behaviors.stream()
                    .filter(b -> b.getTargetId().equals(post.getId()))
                    .mapToDouble(b -> getActionWeight(b.getActionType()))
                    .sum();

                typeWeights.merge(postType, postWeight, Double::sum);
            }

            // 归一化
            double totalWeight = typeWeights.values().stream()
                .mapToDouble(Double::doubleValue)
                .sum();

            if (totalWeight > 0) {
                for (Map.Entry<String, Double> entry : typeWeights.entrySet()) {
                    typeWeights.put(entry.getKey(), entry.getValue() / totalWeight);
                }
            }

            log.info("构建用户帖子类型偏好成功: userId={}, typeCount={}", userId, typeWeights.size());
            return typeWeights;

        } catch (Exception e) {
            log.error("构建用户帖子类型偏好失败: userId={}", userId, e);
            return new HashMap<>();
        }
    }

    /**
     * 保存用户画像到数据库
     * 
     * @param userId 用户ID
     * @return 是否成功
     */
    public boolean saveUserProfile(Long userId) {
        if (userId == null) {
            return false;
        }

        try {
            // 构建标签偏好
            Map<String, Double> tagPreferences = buildUserTagPreferences(userId);
            
            // 构建帖子类型偏好
            Map<String, Double> postTypePreferences = buildPostTypePreferences(userId);

            // 构建用户向量并存储到Redis
            float[] userVector = buildUserInterestVector(userId);
            String vectorKey = "user:vector:" + userId;
            vectorStoreService.updateUserVector(userId, userVector);

            // 保存或更新用户画像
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
     * 异步刷新用户画像
     * 重新计算用户兴趣向量和偏好标签
     * 
     * @param userId 用户ID
     */
    @Async
    public void refreshUserProfile(Long userId) {
        if (userId == null) {
            return;
        }

        try {
            log.info("开始刷新用户画像: userId={}", userId);

            // 重新计算并保存画像
            saveUserProfile(userId);

            // 清除缓存（由于使用了@Cacheable，需要手动清除）
            // TODO: 集成Spring Cache后添加缓存清除逻辑

            log.info("用户画像刷新成功: userId={}", userId);

        } catch (Exception e) {
            log.error("用户画像刷新失败: userId={}", userId, e);
        }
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
     * 获取行为权重
     * 
     * @param actionType 行为类型
     * @return 权重值
     */
    private double getActionWeight(String actionType) {
        return ACTION_WEIGHTS.getOrDefault(actionType, 1.0);
    }

    /**
     * 获取用户画像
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
}
