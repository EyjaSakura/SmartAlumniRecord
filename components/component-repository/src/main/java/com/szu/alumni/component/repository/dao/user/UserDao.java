package com.szu.alumni.component.repository.dao.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.user.request.UserPagesRequest;
import com.szu.alumni.component.common.entity.user.UserEntity;

import java.util.List;

/**
 * 用户表的数据库访问接口
 */
public interface UserDao extends IService<UserEntity> {
    /**
     * 根据用户名和密码查询用户
     * 
     * @param username 用户名
     * @param password 密码
     * @return 用户实体
     */
    UserEntity getOneByUsernamePassword(String username, String password);

    /**
     * 根据用户名查询用户是否存在
     * 
     * @param username 用户名
     * @return 是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 根据微信小程序登录凭证查询用户
     * 
     * @param openId 微信小程序登录凭证
     * @return 用户实体
     */
    UserEntity getOneByWxOpenId(String openId);

    /**
     * 分页查询用户信息
     *
     * @param request 分页查询条件
     * @return 分页结果
     */
    Page<UserEntity> selectNoAdminUserPages(UserPagesRequest request);

    /**
     * 更新用户身份 - 用户类型
     * @param userId 用户id
     * @param identity 用户身份
     */
    Boolean updateIdentity(Long userId, Integer identity);

    /**
     * 根据真实姓名查询用户
     * @param realName 真实姓名
     * @return 用户实体
     */
    List<UserEntity> getListByRealName(String realName);

    /**
     * 根据真实姓名 或 手机号 查询用户
     * @param realName 真实姓名
     * @param phone 手机号
     * @return 用户实体
     */
    List<UserEntity> getListByRealNameOrPhone(String realName, String phone);

    /**
     * 根据用户ids批量查询用户核心数据
     */
    List<UserEntity> getListByIds(List<Long> ids);

    /**
     * userType查询用户id
     * @param userType 用户类型
     * @return 用户ids
     */
    List<Long> getIdsByUserType(Integer userType);

    /**
     * userType查询用户信息
     * @param userType 用户类型
     * @return 用户信息
     */
    List<UserEntity> getListByUserType(Integer userType);

    /**
     * 改变用户 启用禁用状态
     * @param userId 用户id
     * @return 是否成功
     */
    Boolean changeUserStatus(Long userId, Integer status);
}
