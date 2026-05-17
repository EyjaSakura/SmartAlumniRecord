package com.szu.alumni.component.repository.dao.score;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.score.UserScoreEntity;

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

}
