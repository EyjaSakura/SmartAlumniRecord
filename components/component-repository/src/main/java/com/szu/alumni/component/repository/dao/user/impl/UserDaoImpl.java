package com.szu.alumni.component.repository.dao.user.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.component.repository.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class UserDaoImpl extends ServiceImpl<UserMapper, UserEntity> implements UserDao {
}
