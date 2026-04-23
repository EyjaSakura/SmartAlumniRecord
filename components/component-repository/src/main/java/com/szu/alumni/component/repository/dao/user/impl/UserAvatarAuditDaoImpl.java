package com.szu.alumni.component.repository.dao.user.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.user.UserAvatarAuditEntity;
import com.szu.alumni.component.repository.dao.user.UserAvatarAuditDao;
import com.szu.alumni.component.repository.mapper.UserAvatarAuditMapper;
import org.springframework.stereotype.Service;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/4/23 18:17
 */
@Service
public class UserAvatarAuditDaoImpl extends ServiceImpl<UserAvatarAuditMapper, UserAvatarAuditEntity> implements UserAvatarAuditDao {
    /**
     * 根据用户ID获取用户头像审核记录
     *
     * @param userId 用户ID
     * @return 用户头像审核记录
     */
    @Override
    public UserAvatarAuditEntity getByUserId(Long userId) {
        return lambdaQuery().eq(UserAvatarAuditEntity::getUserId, userId).one();
    }
}
