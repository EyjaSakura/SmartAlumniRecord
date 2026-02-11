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

    /**
     * 查询用户指定类型的行为记录（支持多种行为类型）
     * 用于构建用户画像时过滤特定行为
     * 
     * @param userId 用户ID
     * @param actionTypes 行为类型列表
     * @param startTime 开始时间
     * @return 行为记录列表
     */
    List<UserBehaviorEntity> listByUserIdAndActionTypes(Long userId, List<String> actionTypes, java.time.LocalDateTime startTime);

    /**
     * 判断用户是否对指定目标有过行为
     * 用于推荐去重
     * 
     * @param userId 用户ID
     * @param targetId 目标ID
     * @param targetType 目标类型
     * @return 是否存在
     */
    boolean existsByUserIdAndTarget(Long userId, Long targetId, String targetType);

    /**
     * 查询用户已读的帖子ID列表
     * 用于推荐去重（VIEW、LIKE、COMMENT 都算已读）
     * 
     * @param userId 用户ID
     * @param days 最近N天
     * @return 帖子ID列表
     */
    List<Long> listReadPostIds(Long userId, int days);

    /**
     * 统计用户某类型行为的数量
     * 
     * @param userId 用户ID
     * @param actionType 行为类型
     * @param startTime 开始时间
     * @return 行为数量
     */
    long countByUserIdAndActionType(Long userId, String actionType, java.time.LocalDateTime startTime);

    /**
     * 查询最近活跃的用户ID列表（去重）
     * 用于定时任务批量更新用户画像
     * 
     * @param startTime 开始时间
     * @return 用户ID列表
     */
    List<Long> listActiveUserIds(java.time.LocalDateTime startTime);
}
