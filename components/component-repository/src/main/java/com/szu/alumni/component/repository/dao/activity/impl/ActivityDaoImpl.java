package com.szu.alumni.component.repository.dao.activity.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.activity.ActivityEntity;
import com.szu.alumni.component.repository.dao.activity.ActivityDao;
import com.szu.alumni.component.repository.mapper.ActivityMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 活动表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class ActivityDaoImpl extends ServiceImpl<ActivityMapper, ActivityEntity> implements ActivityDao {
    
    @Override
    public List<ActivityEntity> listByCreatorUserId(Long creatorUserId) {
        // 根据创建人ID查询活动列表，按开始时间倒序
        return lambdaQuery()
                .eq(ActivityEntity::getCreatorUserId, creatorUserId)
                .orderByDesc(ActivityEntity::getStartTime)
                .list();
    }
    
    @Override
    public List<ActivityEntity> listByClassId(Long classId) {
        // 根据班级ID查询活动列表，按开始时间倒序
        return lambdaQuery()
                .eq(ActivityEntity::getClassId, classId)
                .orderByDesc(ActivityEntity::getStartTime)
                .list();
    }
    
    @Override
    public List<ActivityEntity> listByActivityType(Integer activityType) {
        // 根据活动类型查询活动列表
        return lambdaQuery()
                .eq(ActivityEntity::getActivityType, activityType)
                .orderByDesc(ActivityEntity::getStartTime)
                .list();
    }
    
    @Override
    public List<ActivityEntity> listByStatus(Integer status) {
        // 根据状态查询活动列表
        return lambdaQuery()
                .eq(ActivityEntity::getStatus, status)
                .orderByDesc(ActivityEntity::getStartTime)
                .list();
    }
    
    @Override
    public boolean increaseParticipantCount(Long activityId) {
        // 活动参与人数+1
        return lambdaUpdate()
                .eq(ActivityEntity::getId, activityId)
                .setSql("current_participants = current_participants + 1")
                .update();
    }
    
    @Override
    public boolean decreaseParticipantCount(Long activityId) {
        // 活动参与人数-1（确保不小于0）
        return lambdaUpdate()
                .eq(ActivityEntity::getId, activityId)
                .setSql("current_participants = CASE WHEN current_participants > 0 THEN current_participants - 1 ELSE 0 END")
                .update();
    }
}

