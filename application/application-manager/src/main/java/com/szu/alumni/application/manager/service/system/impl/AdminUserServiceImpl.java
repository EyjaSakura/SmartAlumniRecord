package com.szu.alumni.application.manager.service.system.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.manager.service.system.AdminUserService;
import com.szu.alumni.component.common.constant.SystemConstants;
import com.szu.alumni.component.common.constant.UserTypeConstant;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.role.response.RoleResponse;
import com.szu.alumni.component.common.dto.user.request.AdminUserPagesRequest;
import com.szu.alumni.component.common.dto.user.request.AdminUserUpdateRequest;
import com.szu.alumni.component.common.dto.user.request.CreateCollegeAdminRequest;
import com.szu.alumni.component.common.dto.user.response.AdminUserDetailsResponse;
import com.szu.alumni.component.common.dto.user.response.AdminUserPageResponse;
import com.szu.alumni.component.common.dto.user.response.UserPageResponse;
import com.szu.alumni.component.common.entity.relation.UserRoleEntity;
import com.szu.alumni.component.common.entity.role.RoleEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.repository.dao.relation.UserRoleDao;
import com.szu.alumni.component.repository.dao.role.RoleDao;
import com.szu.alumni.component.repository.dao.user.AdminUserDao;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/11/28 13:16
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private final AdminUserDao adminUserDao;
    private final RoleDao roleDao;
    private final UserRoleDao userRoleDao;

    /**
     * 获取管理员用户分页列表
     * @param request 管理员用户分页查询参数
     * @return 管理员用户分页列表
     */
    @Override
    public PageResult<AdminUserPageResponse> getAdminUserPages(AdminUserPagesRequest request) {
        // 调用 UserDao 的分页查询方法
        Page<UserEntity> page = adminUserDao.selectAdminUserPages(request);

        // 获取所有角色
        List<RoleEntity> roleEntityList = roleDao.list();

        // 将 UserEntity 转换为 AdminUserPageResponse
        List<AdminUserPageResponse> AdminUserPageResponseList = page.getRecords().stream()
                .map(userEntity -> {
                    // 获取用户角色
                    List<Long> userRoles = userRoleDao.listRoleIdsByUserId(userEntity.getId());
                    List<RoleResponse> roles = roleEntityList.stream()
                            .filter(role -> userRoles.contains(role.getId()))
                            .map(role -> {
                                RoleResponse response = new RoleResponse();
                                response.setId(role.getId());
                                response.setRoleCode(role.getRoleCode());
                                response.setRoleName(role.getRoleName());
                                return response;
                            })
                            .toList();
                    return AdminUserPageResponse.builder()
                            .id(userEntity.getId())
                            .username(userEntity.getUsername())
                            .avatar(userEntity.getAvatar())
                            .userType(userEntity.getUserType())
                            .collegeLeaderId(userEntity.getCollegeLeaderId())
                            .roles(roles)
                            .build();
                })
                .toList();

        // 构造返回结果
        return new PageResult<AdminUserPageResponse>(AdminUserPageResponseList, page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * 重置密码
     * 重置密码为默认密码 SystemConstants.DEFAULT_RESET_PASSWORD
     * @param userId 用户ID
     * @return 重置结果
     */
    @Override
    public Boolean resetPassword(Long userId) {
        UserEntity user = adminUserDao.getById(userId);
        AssertUtil.notNull(user, "用户不存在");
        user.setPassword(DigestUtil.md5Hex(SystemConstants.DEFAULT_RESET_PASSWORD));
        return adminUserDao.updateById(user);
    }

    /**
     * 获取管理员用户详情
     * @param userId 用户ID
     * @return 管理员用户详情
     */
    @Override
    public AdminUserDetailsResponse getAdminUserDetails(Long userId) {
        UserEntity user = adminUserDao.getById(userId);
        AssertUtil.notNull(user, "管理员用户不存在");
        // 构建管理员用户详情
        AdminUserDetailsResponse response = AdminUserDetailsResponse.builder()
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .realName(user.getRealName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .status(user.getStatus())
                .userType(user.getUserType())
                .bio(user.getBio())
                .qq(user.getQq())
                .wechat(user.getWechat())
                .collegeLeaderId(user.getCollegeLeaderId())
                .build();
        return response;
    }

    @Override
    public Boolean updateAdminUser(AdminUserUpdateRequest request) {
        UserEntity userEntity = adminUserDao.getById(request.getId());
        AssertUtil.notNull(userEntity, "用户不存在");
        userEntity.setNickname(request.getNickname())
                .setAvatar(request.getAvatar())
                .setRealName(request.getRealName())
                .setEmail(request.getEmail())
                .setPhone(request.getPhone())
                .setStatus(request.getStatus())
                .setBio(request.getBio())
                .setQq(request.getQq())
                .setWechat(request.getWechat());
        return adminUserDao.updateById(userEntity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean createCollegeAdmin(CreateCollegeAdminRequest request) {
        // 创建对应的学院管理员用户
        UserEntity userEntity = UserEntity.builder()
                .username(request.getUsername())
                .password(DigestUtil.md5Hex(SystemConstants.DEFAULT_RESET_PASSWORD))
                .userType(UserTypeConstant.ADMIN.getValue())
                .collegeLeaderId(request.getCollegeId()).build();
        boolean saveUser = adminUserDao.save(userEntity);
        AssertUtil.isTrue(saveUser, "创建用户失败");
        // 赋予用户 学院管理员角色
        RoleEntity collegeAdminRole = roleDao.getOneByRoleCode(SystemConstants.ROLE_COLLEGE_ADMIN);
        AssertUtil.notNull(collegeAdminRole, "学院管理员角色不存在");
        UserRoleEntity userRoleEntity = UserRoleEntity.builder().userId(userEntity.getId()).roleId(collegeAdminRole.getId()).build();
        boolean saveUserRole = userRoleDao.save(userRoleEntity);
        AssertUtil.isTrue(saveUserRole, "创建用户角色失败");
        return true;
    }
}
