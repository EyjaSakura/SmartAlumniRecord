package com.szu.alumni.component.repository.dao.score;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.score.request.UserScorePagesRequest;
import com.szu.alumni.component.common.entity.score.UserScoreEntity;

import java.util.List;

/**
 * 用户积分表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface UserScoreDao extends IService<UserScoreEntity> {
    /**
     * 根据用户ID查询积分账户
     *
     * @param userId 用户ID
     * @return 用户积分账户
     */
    UserScoreEntity getByUserId(Long userId);

    /**
     * 初始化用户积分账户
     *
     * @param userId 用户ID
     * @return 初始化后的积分账户
     */
    UserScoreEntity initAccountIfAbsent(Long userId);

    /**
     * 分页查询用户积分
     * @param request 查询条件
     * @return 分页结果
     */
    Page<UserScoreEntity> getPages(UserScorePagesRequest request, List<Long> userId);

    /**
     * 根据用户ID列表批量查询用户积分
     * @param userIds 用户ID列表
     * @return 用户积分列表
     */
    List<UserScoreEntity> listByUserIds(List<Long> userIds);
}
