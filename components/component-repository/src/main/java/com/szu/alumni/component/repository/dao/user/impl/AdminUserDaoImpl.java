package com.szu.alumni.component.repository.dao.user.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.constant.UserTypeConstant;
import com.szu.alumni.component.common.dto.user.request.AdminUserPagesRequest;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.repository.dao.user.AdminUserDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.component.repository.mapper.UserMapper;
import org.springframework.stereotype.Service;

/**
 *
 * 用户表的数据库访问接口 - 管理员管理专属
 * @Author : Zys
 * @create 2025/11/28 13:17
 */
@Service
public class AdminUserDaoImpl extends ServiceImpl<UserMapper, UserEntity> implements AdminUserDao {
    @Override
    public Page<UserEntity> selectAdminUserPages(AdminUserPagesRequest request) {
        return lambdaQuery()
                .like(StrUtil.isNotBlank(request.getUsername()),UserEntity::getUsername, request.getUsername())
                .eq(UserEntity::getUserType, UserTypeConstant.ADMIN.getValue())
                .page(new Page<>(request.getCurrent(), request.getSize()));
    }
}
