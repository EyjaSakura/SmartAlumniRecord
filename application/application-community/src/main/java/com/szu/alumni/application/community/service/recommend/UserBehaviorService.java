package com.szu.alumni.application.community.service.recommend;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.szu.alumni.component.common.entity.recommend.UserBehaviorEntity;
import com.szu.alumni.component.repository.dao.recommend.UserBehaviorDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 用户行为记录服务
 * 负责记录用户的所有行为轨迹，用于构建用户画像
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserBehaviorService {

    private final UserBehaviorDao userBehaviorDao;

    /**
     * 记录用户行为（同步）
     * 
     * @param userId 用户ID
     * @param actionType 行为类型
     * @param targetId 目标ID（帖子ID/评论ID等）
     * @return 是否成功
     */
    public boolean recordBehavior(Long userId, String actionType, Long targetId) {
        return recordBehavior(userId, actionType, targetId, UserBehaviorEntity.TargetType.POST);
    }

    /**
     * 记录用户行为（同步，带目标类型）
     * 
     * @param userId 用户ID
     * @param actionType 行为类型
     * @param targetId 目标ID
     * @param targetType 目标类型
     * @return 是否成功
     */
    public boolean recordBehavior(Long userId, String actionType, Long targetId, String targetType) {
        if (userId == null || actionType == null || targetId == null) {
            log.warn("参数为空，无法记录行为");
            return false;
        }

        try {
            UserBehaviorEntity behavior = UserBehaviorEntity.builder()
                .userId(userId)
                .actionType(actionType)
                .targetId(targetId)
                .targetType(targetType)
                .build();

            boolean success = userBehaviorDao.save(behavior);
            
            if (success) {
                log.debug("记录用户行为成功: userId={}, action={}, targetId={}", 
                    userId, actionType, targetId);
            }
            
            return success;

        } catch (Exception e) {
            log.error("记录用户行为失败: userId={}, action={}, targetId={}", 
                userId, actionType, targetId, e);
            return false;
        }
    }

    /**
     * 记录用户行为（带扩展信息）
     * 
     * @param userId 用户ID
     * @param actionType 行为类型
     * @param targetId 目标ID
     * @param targetType 目标类型
     * @param extraInfo 扩展信息（如停留时长、来源页面等）
     * @return 是否成功
     */
    public boolean recordBehavior(Long userId, String actionType, Long targetId, 
                                  String targetType, Map<String, Object> extraInfo) {
        if (userId == null || actionType == null || targetId == null) {
            return false;
        }

        try {
            UserBehaviorEntity behavior = UserBehaviorEntity.builder()
                .userId(userId)
                .actionType(actionType)
                .targetId(targetId)
                .targetType(targetType)
                .extraInfo(extraInfo)
                .build();

            return userBehaviorDao.save(behavior);

        } catch (Exception e) {
            log.error("记录用户行为失败: userId={}, action={}, targetId={}", 
                userId, actionType, targetId, e);
            return false;
        }
    }

    /**
     * 异步记录用户行为
     * 用于性能敏感的场景，不阻塞主流程
     * 
     * @param behavior 行为实体
     */
    @Async
    public void recordBehaviorAsync(UserBehaviorEntity behavior) {
        if (behavior == null) {
            return;
        }

        try {
            userBehaviorDao.save(behavior);
            log.debug("异步记录用户行为成功: userId={}, action={}", 
                behavior.getUserId(), behavior.getActionType());

        } catch (Exception e) {
            log.error("异步记录用户行为失败: userId={}, action={}", 
                behavior.getUserId(), behavior.getActionType(), e);
        }
    }

    /**
     * 异步记录用户行为（简化版）
     * 
     * @param userId 用户ID
     * @param actionType 行为类型
     * @param targetId 目标ID
     */
    @Async
    public void recordBehaviorAsync(Long userId, String actionType, Long targetId) {
        UserBehaviorEntity behavior = UserBehaviorEntity.of(userId, actionType, targetId);
        recordBehaviorAsync(behavior);
    }

    /**
     * 查询用户最近N天的行为记录
     * 
     * @param userId 用户ID
     * @param days 天数
     * @return 行为记录列表
     */
    public List<UserBehaviorEntity> getUserRecentBehaviors(Long userId, int days) {
        if (userId == null || days <= 0) {
            return List.of();
        }

        try {
            LocalDateTime startTime = LocalDateTime.now().minusDays(days);
            
            LambdaQueryWrapper<UserBehaviorEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserBehaviorEntity::getUserId, userId)
                   .ge(UserBehaviorEntity::getCreateTime, startTime)
                   .orderByDesc(UserBehaviorEntity::getCreateTime);

            return userBehaviorDao.list(wrapper);

        } catch (Exception e) {
            log.error("查询用户最近行为失败: userId={}, days={}", userId, days, e);
            return List.of();
        }
    }

    /**
     * 判断用户是否已互动过某个帖子
     * 用于去重，避免重复推荐
     * 
     * @param userId 用户ID
     * @param postId 帖子ID
     * @return 是否已互动
     */
    public boolean hasUserInteracted(Long userId, Long postId) {
        if (userId == null || postId == null) {
            return false;
        }

        try {
            LambdaQueryWrapper<UserBehaviorEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserBehaviorEntity::getUserId, userId)
                   .eq(UserBehaviorEntity::getTargetId, postId)
                   .eq(UserBehaviorEntity::getTargetType, UserBehaviorEntity.TargetType.POST)
                   .last("LIMIT 1");

            return userBehaviorDao.count(wrapper) > 0;

        } catch (Exception e) {
            log.error("判断用户是否互动失败: userId={}, postId={}", userId, postId, e);
            return false;
        }
    }

    /**
     * 获取用户已读的帖子ID集合
     * 用于推荐去重
     * 
     * @param userId 用户ID
     * @param days 最近N天
     * @return 帖子ID集合
     */
    public List<Long> getUserReadPostIds(Long userId, int days) {
        if (userId == null) {
            return List.of();
        }

        try {
            LocalDateTime startTime = LocalDateTime.now().minusDays(days);
            
            LambdaQueryWrapper<UserBehaviorEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserBehaviorEntity::getUserId, userId)
                   .ge(UserBehaviorEntity::getCreateTime, startTime)
                   .eq(UserBehaviorEntity::getTargetType, UserBehaviorEntity.TargetType.POST)
                   .in(UserBehaviorEntity::getActionType, 
                       UserBehaviorEntity.ActionType.VIEW,
                       UserBehaviorEntity.ActionType.LIKE,
                       UserBehaviorEntity.ActionType.COMMENT);

            List<UserBehaviorEntity> behaviors = userBehaviorDao.list(wrapper);
            
            return behaviors.stream()
                .map(UserBehaviorEntity::getTargetId)
                .distinct()
                .toList();

        } catch (Exception e) {
            log.error("获取用户已读帖子失败: userId={}", userId, e);
            return List.of();
        }
    }

    /**
     * 批量记录用户行为
     * 
     * @param behaviors 行为列表
     * @return 成功数量
     */
    public int batchRecordBehaviors(List<UserBehaviorEntity> behaviors) {
        if (behaviors == null || behaviors.isEmpty()) {
            return 0;
        }

        try {
            boolean success = userBehaviorDao.saveBatch(behaviors);
            
            if (success) {
                log.info("批量记录用户行为成功: count={}", behaviors.size());
                return behaviors.size();
            }
            
            return 0;

        } catch (Exception e) {
            log.error("批量记录用户行为失败: count={}", behaviors.size(), e);
            return 0;
        }
    }

    /**
     * 统计用户某类型行为的数量
     * 
     * @param userId 用户ID
     * @param actionType 行为类型
     * @param days 最近N天
     * @return 行为数量
     */
    public long countUserBehavior(Long userId, String actionType, int days) {
        if (userId == null || actionType == null) {
            return 0;
        }

        try {
            LocalDateTime startTime = LocalDateTime.now().minusDays(days);
            
            LambdaQueryWrapper<UserBehaviorEntity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserBehaviorEntity::getUserId, userId)
                   .eq(UserBehaviorEntity::getActionType, actionType)
                   .ge(UserBehaviorEntity::getCreateTime, startTime);

            return userBehaviorDao.count(wrapper);

        } catch (Exception e) {
            log.error("统计用户行为失败: userId={}, actionType={}", userId, actionType, e);
            return 0;
        }
    }
}
