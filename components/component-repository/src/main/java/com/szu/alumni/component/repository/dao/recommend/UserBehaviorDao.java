package com.szu.alumni.component.repository.dao.recommend;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.recommend.UserBehaviorEntity;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户行为记录数据访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface UserBehaviorDao extends IService<UserBehaviorEntity> {

    /**
     * 查询用户最近的行为记录
     * 
     * @param userId 用户ID
     * @param startTime 开始时间
     * @return 行为记录列表
     */
    List<UserBehaviorEntity> listRecentByUserId(Long userId, LocalDateTime startTime);

    /**
     * 查询用户指定类型的行为记录
     * 
     * @param userId 用户ID
     * @param actionType 行为类型
     * @param limit 限制数量
     * @return 行为记录列表
     */
    List<UserBehaviorEntity> listByUserIdAndActionType(Long userId, String actionType, int limit);

    /**
     * 查询用户对指定目标的行为
     * 
     * @param userId 用户ID
     * @param targetId 目标ID
     * @param targetType 目标类型
     * @return 行为记录列表
     */
    List<UserBehaviorEntity> listByUserIdAndTarget(Long userId, Long targetId, String targetType);

    /**
     * 批量保存用户行为
     * 
     * @param behaviors 行为列表
     * @return 是否成功
     */
    boolean saveBatch(List<UserBehaviorEntity> behaviors);

    /**
     * 记录用户行为
     * 
     * @param userId 用户ID
     * @param actionType 行为类型
     * @param targetId 目标ID
     * @param targetType 目标类型
     * @return 是否成功
     */
    boolean recordBehavior(Long userId, String actionType, Long targetId, String targetType);
}
