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
}
