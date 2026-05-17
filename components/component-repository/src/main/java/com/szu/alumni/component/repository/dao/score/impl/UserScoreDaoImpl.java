package com.szu.alumni.component.repository.dao.score.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.score.UserScoreEntity;
import com.szu.alumni.component.repository.dao.score.UserScoreDao;
import com.szu.alumni.component.repository.mapper.UserScoreMapper;
import org.springframework.stereotype.Service;

/**
 * 用户积分表的数据库访问接口实现
 * 
 * @author SmartAlumniRecord
 */
@Service
public class UserScoreDaoImpl extends ServiceImpl<UserScoreMapper, UserScoreEntity> implements UserScoreDao {

    @Override
    public UserScoreEntity getByUserId(Long userId) {
        return lambdaQuery()
                .eq(UserScoreEntity::getUserId, userId)
                .one();
    }

    @Override
    public UserScoreEntity initAccountIfAbsent(Long userId) {
        // 先查询，避免重复初始化
        UserScoreEntity existAccount = getByUserId(userId);
        if (existAccount != null) {
            return existAccount;
        }
        // 创建默认积分账户（初始分为0）
        UserScoreEntity initAccount = UserScoreEntity.builder()
                .userId(userId)
                .availableScore(0)
                .totalIncome(0)
                .totalExpend(0)
                .build();
        save(initAccount);
        // 再查一次，兼容并发下唯一索引冲突后的读取
        return getByUserId(userId);
    }
}
