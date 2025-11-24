package com.szu.alumni.component.repository.dao.user.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.dto.user.request.UserPagesRequest;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.component.repository.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class UserDaoImpl extends ServiceImpl<UserMapper, UserEntity> implements UserDao {
    @Override
    public UserEntity getOneByUsernamePassword(String username, String password) {
        return lambdaQuery()
                .eq(UserEntity::getUsername, username)
                .eq(UserEntity::getPassword, password)
                .one();
    }

    @Override
    public boolean existsByUsername(String username) {
        return lambdaQuery()
                .eq(UserEntity::getUsername, username)
                .exists();
    }

    @Override
    public UserEntity getOneByWxOpenId(String wxMpCode) {
        return lambdaQuery()
                .eq(UserEntity::getWxMpCode, wxMpCode)
                .one();
    }

    @Override
    public Page<UserEntity> selectUserPages(UserPagesRequest request) {
        return lambdaQuery()
                .like(StrUtil.isNotBlank(request.getUsername()),UserEntity::getUsername, request.getUsername())
                .page(new Page<>(request.getCurrent(), request.getSize()));
    }
}