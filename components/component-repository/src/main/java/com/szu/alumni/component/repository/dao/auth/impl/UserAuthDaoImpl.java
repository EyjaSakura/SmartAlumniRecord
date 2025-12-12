package com.szu.alumni.component.repository.dao.auth.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.auth.UserAuthEntity;
import com.szu.alumni.component.repository.dao.auth.UserAuthDao;
import com.szu.alumni.component.repository.mapper.UserAuthMapper;
import org.springframework.stereotype.Service;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/11 10:55
 */
@Service
public class UserAuthDaoImpl extends ServiceImpl<UserAuthMapper, UserAuthEntity> implements UserAuthDao {

    /**
     * 根据用户ID查询认证信息
     *
     * @param userId 用户ID
     * @return 认证信息
     */
    @Override
    public UserAuthEntity getByUserId(Long userId) {
        return lambdaQuery().eq(UserAuthEntity::getUserId, userId).one();
    }
}

