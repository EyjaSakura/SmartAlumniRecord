package com.szu.alumni.component.repository.dao.user;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.user.UserEntity;

/**
 * 用户表的数据库访问接口
 */
public interface UserDao extends IService<UserEntity> {
    UserEntity getOneByUsernamePassword(String username, String password);

    boolean existsByUsername(String queryWrapper);
}
