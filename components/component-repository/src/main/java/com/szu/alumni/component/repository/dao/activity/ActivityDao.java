package com.szu.alumni.component.repository.dao.activity;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.activity.ActivityEntity;

import java.util.List;

/**
 * 活动表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface ActivityDao extends IService<ActivityEntity> {
    
    /**
     * 根据创建人ID查询活动列表
     * 
     * @param creatorUserId 创建人ID
     * @return 活动列表
     */
    List<ActivityEntity> listByCreatorUserId(Long creatorUserId);
    
    /**
     * 根据班级ID查询活动列表
     * 
     * @param classId 班级ID
     * @return 活动列表
     */
    List<ActivityEntity> listByClassId(Long classId);
    
    /**
     * 根据活动类型查询活动列表
     * 
     * @param activityType 活动类型
     * @return 活动列表
     */
    List<ActivityEntity> listByActivityType(Integer activityType);
    
    /**
     * 根据状态查询活动列表
     * 
     * @param status 活动状态
     * @return 活动列表
     */
    List<ActivityEntity> listByStatus(Integer status);
    
    /**
     * 活动参与人数+1
     * 
     * @param activityId 活动ID
     * @return 是否成功
     */
    boolean increaseParticipantCount(Long activityId);
    
    /**
     * 活动参与人数-1
     * 
     * @param activityId 活动ID
     * @return 是否成功
     */
    boolean decreaseParticipantCount(Long activityId);
}

