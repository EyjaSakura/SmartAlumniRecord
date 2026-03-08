package com.szu.alumni.component.repository.dao.recommend.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.recommend.UserBehaviorEntity;
import com.szu.alumni.component.repository.dao.recommend.UserBehaviorDao;
import com.szu.alumni.component.repository.mapper.UserBehaviorMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户行为记录数据访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class UserBehaviorDaoImpl extends ServiceImpl<UserBehaviorMapper, UserBehaviorEntity> implements UserBehaviorDao {

    @Override
    public List<UserBehaviorEntity> listRecentByUserId(Long userId, LocalDateTime startTime) {
        // 查询用户最近的行为记录
        return lambdaQuery()
                .eq(UserBehaviorEntity::getUserId, userId)
                .ge(UserBehaviorEntity::getCreateTime, startTime)
                .orderByDesc(UserBehaviorEntity::getCreateTime)
                .list();
    }

    @Override
    public List<UserBehaviorEntity> listByUserIdAndActionType(Long userId, String actionType, int limit) {
        // 查询用户指定类型的行为记录
        return lambdaQuery()
                .eq(UserBehaviorEntity::getUserId, userId)
                .eq(UserBehaviorEntity::getActionType, actionType)
                .orderByDesc(UserBehaviorEntity::getCreateTime)
                .last("LIMIT " + limit)
                .list();
    }

    @Override
    public List<UserBehaviorEntity> listByUserIdAndTarget(Long userId, Long targetId, String targetType) {
        // 查询用户对指定目标的行为
        return lambdaQuery()
                .eq(UserBehaviorEntity::getUserId, userId)
                .eq(UserBehaviorEntity::getTargetId, targetId)
                .eq(UserBehaviorEntity::getTargetType, targetType)
                .orderByDesc(UserBehaviorEntity::getCreateTime)
                .list();
    }

    @Override
    public boolean saveBatch(List<UserBehaviorEntity> behaviors) {
        // 批量保存用户行为
        return saveBatch(behaviors, 1000);
    }

    @Override
    public boolean recordBehavior(Long userId, String actionType, Long targetId, String targetType) {
        // 记录用户行为
        UserBehaviorEntity behavior = UserBehaviorEntity.of(userId, actionType, targetId, targetType);
        return save(behavior);
    }

    @Override
    public List<UserBehaviorEntity> listByUserIdAndActionTypes(Long userId, List<String> actionTypes, java.time.LocalDateTime startTime) {
        // 查询用户指定类型的行为记录（支持多种行为类型）
        if (actionTypes == null || actionTypes.isEmpty()) {
            return List.of();
        }
        return lambdaQuery()
                .eq(UserBehaviorEntity::getUserId, userId)
                .in(UserBehaviorEntity::getActionType, actionTypes)
                .ge(UserBehaviorEntity::getCreateTime, startTime)
                .orderByDesc(UserBehaviorEntity::getCreateTime)
                .list();
    }

    @Override
    public boolean existsByUserIdAndTarget(Long userId, Long targetId, String targetType) {
        // 判断用户是否对指定目标有过行为
        return lambdaQuery()
                .eq(UserBehaviorEntity::getUserId, userId)
                .eq(UserBehaviorEntity::getTargetId, targetId)
                .eq(UserBehaviorEntity::getTargetType, targetType)
                .exists();
    }

    @Override
    public List<Long> listReadPostIds(Long userId, int days) {
        // 查询用户已读的帖子ID列表
        // VIEW（浏览详情）和 LIKE（点赞）都视为"已读"，不再重复推送
        // COMMENT 同理，评论过说明用户已深度互动
        java.time.LocalDateTime startTime = java.time.LocalDateTime.now().minusDays(days);

        List<UserBehaviorEntity> behaviors = lambdaQuery()
                .eq(UserBehaviorEntity::getUserId, userId)
                .ge(UserBehaviorEntity::getCreateTime, startTime)
                .eq(UserBehaviorEntity::getTargetType, UserBehaviorEntity.TargetType.POST)
                .in(UserBehaviorEntity::getActionType,
                        UserBehaviorEntity.ActionType.VIEW,
                        UserBehaviorEntity.ActionType.LIKE,
                        UserBehaviorEntity.ActionType.COMMENT)
                .select(UserBehaviorEntity::getTargetId)
                .list();

        return behaviors.stream()
                .map(UserBehaviorEntity::getTargetId)
                .distinct()
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public long countByUserIdAndActionType(Long userId, String actionType, java.time.LocalDateTime startTime) {
        // 统计用户某类型行为的数量
        return lambdaQuery()
                .eq(UserBehaviorEntity::getUserId, userId)
                .eq(UserBehaviorEntity::getActionType, actionType)
                .ge(UserBehaviorEntity::getCreateTime, startTime)
                .count();
    }

    @Override
    public List<Long> listActiveUserIds(java.time.LocalDateTime startTime) {
        // 查询最近活跃的用户ID列表（去重）
        List<UserBehaviorEntity> behaviors = lambdaQuery()
                .ge(UserBehaviorEntity::getCreateTime, startTime)
                .select(UserBehaviorEntity::getUserId)
                .list();

        return behaviors.stream()
                .map(UserBehaviorEntity::getUserId)
                .distinct()
                .collect(java.util.stream.Collectors.toList());
    }
}
