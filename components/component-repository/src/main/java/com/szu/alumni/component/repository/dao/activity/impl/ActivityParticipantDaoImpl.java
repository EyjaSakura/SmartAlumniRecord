package com.szu.alumni.component.repository.dao.activity.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.activity.ActivityParticipantEntity;
import com.szu.alumni.component.repository.dao.activity.ActivityParticipantDao;
import com.szu.alumni.component.repository.mapper.ActivityParticipantMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 活动参与表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class ActivityParticipantDaoImpl extends ServiceImpl<ActivityParticipantMapper, ActivityParticipantEntity> implements ActivityParticipantDao {
    
    @Override
    public List<ActivityParticipantEntity> listByActivityId(Long activityId) {
        // 根据活动ID查询参与者列表，按报名时间正序
        return lambdaQuery()
                .eq(ActivityParticipantEntity::getActivityId, activityId)
                .orderByAsc(ActivityParticipantEntity::getCreateTime)
                .list();
    }
    
    @Override
    public List<ActivityParticipantEntity> listByUserId(Long userId) {
        // 根据用户ID查询参与的活动列表，按报名时间倒序
        return lambdaQuery()
                .eq(ActivityParticipantEntity::getUserId, userId)
                .orderByDesc(ActivityParticipantEntity::getCreateTime)
                .list();
    }
    
    @Override
    public List<ActivityParticipantEntity> listByActivityIdAndStatus(Long activityId, Integer participantStatus) {
        // 根据活动ID和参与状态查询参与者列表
        return lambdaQuery()
                .eq(ActivityParticipantEntity::getActivityId, activityId)
                .eq(ActivityParticipantEntity::getParticipantStatus, participantStatus)
                .orderByAsc(ActivityParticipantEntity::getCreateTime)
                .list();
    }
    
    @Override
    public boolean existsByActivityIdAndUserId(Long activityId, Long userId) {
        // 判断用户是否已报名某个活动
        return lambdaQuery()
                .eq(ActivityParticipantEntity::getActivityId, activityId)
                .eq(ActivityParticipantEntity::getUserId, userId)
                .exists();
    }
}

