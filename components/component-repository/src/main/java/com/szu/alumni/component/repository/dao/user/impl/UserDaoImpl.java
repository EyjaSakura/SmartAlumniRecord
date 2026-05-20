package com.szu.alumni.component.repository.dao.user.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.constant.UserTypeConstant;
import com.szu.alumni.component.common.dto.user.request.UserPagesRequest;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.component.repository.mapper.UserMapper;
import lombok.val;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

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
    public UserEntity getOneByWxOpenId(String openId) {
        return lambdaQuery()
                .eq(UserEntity::getWxOpenid, openId)
                .one();
    }

    @Override
    public Page<UserEntity> selectNoAdminUserPages(UserPagesRequest request) {
        return lambdaQuery()
                .eq(request.getStatus() != null, UserEntity::getStatus, request.getStatus())
                .eq(request.getUserType() != null, UserEntity::getUserType, request.getUserType())
                .eq(request.getPhone() != null, UserEntity::getPhone, request.getPhone())
                .ne(UserEntity::getUserType, UserTypeConstant.ADMIN.getValue())
                .like(StrUtil.isNotBlank(request.getRealName()), UserEntity::getRealName, request.getRealName())
                .page(new Page<>(request.getCurrent(), request.getSize()));
    }

    /**
     * 更新用户身份 - 用户类型
     *
     * @param userId   用户id
     * @param identity 用户身份
     */
    @Override
    public Boolean updateIdentity(Long userId, Integer identity) {
        return lambdaUpdate()
                .eq(UserEntity::getId, userId)
                .set(UserEntity::getUserType, identity)
                .update();
    }

    /**
     * 根据真实姓名查询用户
     *
     * @param realName 真实姓名
     * @return 用户实体 id + 真实姓名
     */
    @Override
    public List<UserEntity> getListByRealName(String realName) {
        return lambdaQuery()
                .select(UserEntity::getId,UserEntity::getRealName)
                .eq(UserEntity::getRealName, realName).list();
    }

    /**
     * 根据真实姓名 或 手机号 查询用户
     *
     * @param realName 真实姓名
     * @param phone    手机号
     * @return 用户实体
     */
    @Override
    public List<UserEntity> getListByRealNameOrPhone(String realName, String phone) {
        if (StrUtil.isBlank(realName) && StrUtil.isBlank(phone)) {
            return List.of();
        }
        return lambdaQuery()
                .select(UserEntity::getId, UserEntity::getRealName, UserEntity::getPhone)
                .eq(StrUtil.isNotBlank(realName), UserEntity::getRealName, realName)
                .eq(StrUtil.isNotBlank(phone), UserEntity::getPhone, phone)
                .list();
    }

    @Override
    public List<UserEntity> getListByIds(List<Long> ids) {
        return lambdaQuery()
                .select(UserEntity::getId, UserEntity::getUserType, UserEntity::getRealName,UserEntity::getPhone,UserEntity::getNickname, UserEntity::getAvatar)
                .in(UserEntity::getId, ids)
                .list();
    }

    @Override
    public List<Long> getIdsByUserType(Integer userType) {
        List<UserEntity> users = lambdaQuery()
                .eq(UserEntity::getUserType, userType)
                .list();
        return users.stream().map(UserEntity::getId).collect(Collectors.toList());
    }

    /**
     * userType查询用户信息
     *
     * @param userType 用户类型
     * @return 用户信息
     */
    @Override
    public List<UserEntity> getListByUserType(Integer userType) {
        return lambdaQuery().eq(UserEntity::getUserType,userType).list();
    }

    /**
     * 改变用户 启用禁用状态
     *
     * @param userId 用户id
     * @return 是否成功
     */
    @Override
    public Boolean changeUserStatus(Long userId, Integer status) {
        return lambdaUpdate()
                .eq(UserEntity::getId, userId)
                .set(UserEntity::getStatus, status)
                .update();
    }
}