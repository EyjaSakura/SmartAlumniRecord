package com.szu.alumni.application.auth.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.auth.service.UserService;
import com.szu.alumni.component.common.constant.SystemConstants;
import com.szu.alumni.component.common.constant.UserTypeConstant;
import com.szu.alumni.component.common.dto.role.response.RoleResponse;
import com.szu.alumni.component.common.dto.user.request.CreateCollegeAdminRequest;
import com.szu.alumni.component.common.dto.user.request.UserPagesRequest;
import com.szu.alumni.component.common.dto.user.response.UserPageResponse;
import com.szu.alumni.component.common.entity.relation.UserRoleEntity;
import com.szu.alumni.component.common.entity.role.RoleEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.repository.dao.relation.UserRoleDao;
import com.szu.alumni.component.repository.dao.role.RoleDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.xmlbeans.UserType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户信息服务实现类
 * 提供用户-信息管理相关的业务逻辑
 *
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final UserRoleDao userRoleDao;
    private final RoleDao roleDao;

    /**
     * 获取用户分页信息
     * 返回基本信息+角色信息
     * @param request 请求参数
     * @return 分页结果
     */
    @Override
    public PageResult<UserPageResponse> getUserPages(UserPagesRequest request) {
        // 调用 UserDao 的分页查询方法
        Page<UserEntity> page = userDao.selectUserPages(request);

        // 获取所有角色
        List<RoleEntity> roleEntityList = roleDao.list();

        // 将 UserEntity 转换为 UserPageResponse
        List<UserPageResponse> userPageResponseList = page.getRecords().stream()
                .map(userEntity -> {
                    UserPageResponse vo = new UserPageResponse();
                    vo.setId(userEntity.getId());
                    vo.setUsername(userEntity.getUsername());
                    vo.setWxMpCode(userEntity.getWxMpCode());
                    vo.setAvatar(userEntity.getAvatar());
                    vo.setUserType(userEntity.getUserType());
                    // 获取用户角色
                    List<Long> userRoles = userRoleDao.listRoleIdsByUserId(userEntity.getId());
                    List<RoleResponse> roleResponses = roleEntityList.stream()
                            .filter(role -> userRoles.contains(role.getId()))
                            .map(role -> {
                                RoleResponse response = new RoleResponse();
                                response.setId(role.getId());
                                response.setRoleCode(role.getRoleCode());
                                response.setRoleName(role.getRoleName());
                                return response;
                            })
                            .toList();
                    vo.setRoles(roleResponses);
                    return vo;
                })
                .collect(Collectors.toList());

        // 构造返回结果
        return new PageResult<UserPageResponse>(userPageResponseList, page.getTotal(), page.getCurrent(), page.getSize());

    }

    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    @Override
    public UserEntity getUserById(Long userId) {
        UserEntity user = userDao.getById(userId);
        AssertUtil.notNull(user, "用户不存在");
        return user;
    }

    /**
     * 重置密码
     * 重置密码为默认密码 SystemConstants.DEFAULT_RESET_PASSWORD
     * @param userId 用户ID
     * @return 重置结果
     */
    @Override
    public Boolean resetPassword(Long userId) {
        UserEntity user = userDao.getById(userId);
        AssertUtil.notNull(user, "用户不存在");
        user.setPassword(DigestUtil.md5Hex(SystemConstants.DEFAULT_RESET_PASSWORD));
        return userDao.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createCollegeAdmin(CreateCollegeAdminRequest request) {
        // 创建对应的学院管理员用户
        UserEntity userEntity = UserEntity.builder()
                .username(request.getUsername())
                .nickname(request.getCollegeName() + "管理员")
                .password(DigestUtil.md5Hex(SystemConstants.DEFAULT_RESET_PASSWORD))
                .userType(UserTypeConstant.ADMIN.getValue())
                .collegeLeaderId(request.getCollegeId()).build();
        boolean saveUser = userDao.save(userEntity);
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
