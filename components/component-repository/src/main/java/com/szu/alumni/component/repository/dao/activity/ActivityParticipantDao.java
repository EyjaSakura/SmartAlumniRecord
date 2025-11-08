package com.szu.alumni.component.repository.dao.activity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.activity.ActivityParticipantEntity;

import java.util.List;

/**
 * 活动参与表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface ActivityParticipantDao extends IService<ActivityParticipantEntity> {
    
    /**
     * 根据活动ID查询参与者列表
     * 
     * @param activityId 活动ID
     * @return 参与者列表
     */
    List<ActivityParticipantEntity> listByActivityId(Long activityId);
    
    /**
     * 根据用户ID查询参与的活动列表
     * 
     * @param userId 用户ID
     * @return 参与记录列表
     */
    List<ActivityParticipantEntity> listByUserId(Long userId);
    
    /**
     * 根据活动ID和参与状态查询参与者列表
     * 
     * @param activityId 活动ID
     * @param participantStatus 参与状态
     * @return 参与者列表
     */
    List<ActivityParticipantEntity> listByActivityIdAndStatus(Long activityId, Integer participantStatus);
    
    /**
     * 判断用户是否已报名某个活动
     * 
     * @param activityId 活动ID
     * @param userId 用户ID
     * @return 是否已报名
     */
    boolean existsByActivityIdAndUserId(Long activityId, Long userId);
}

