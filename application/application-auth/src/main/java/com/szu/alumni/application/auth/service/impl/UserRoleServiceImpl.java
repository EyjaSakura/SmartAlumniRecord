package com.szu.alumni.application.auth.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.szu.alumni.application.auth.service.UserRoleService;
import com.szu.alumni.component.aop.annotation.CacheDoubleDelete;
import com.szu.alumni.component.aop.annotation.Log;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.common.dto.role.response.RoleResponse;
import com.szu.alumni.component.common.dto.user.request.UpdateUserRolesRequest;
import com.szu.alumni.component.common.entity.relation.UserRoleEntity;
import com.szu.alumni.component.common.entity.role.RoleEntity;
import com.szu.alumni.component.common.enums.RoleEnum;
import com.szu.alumni.component.repository.dao.relation.UserRoleDao;
import com.szu.alumni.component.repository.dao.role.RoleDao;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户角色服务实现类
 * 提供用户-角色关联管理相关的业务逻辑
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserRoleServiceImpl implements UserRoleService {

    private final UserRoleDao userRoleDao;
    private final RoleDao roleDao;

    /**
     * 更新用户角色（覆盖式更新）
     * 先清空用户现有角色，再分配新角色
     *
     * @param request 更新用户角色请求
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheDoubleDelete(prefix = CacheConstants.USER_PERMISSION_STRING_KEY)
    @Log(module = "用户角色管理", action = "更新角色", description = "更新用户角色")
    public Boolean updateUserRoles(UpdateUserRolesRequest request) {
        Long userId = request.getUserId();
        log.info("开始更新用户角色（覆盖式）：userId={}, newRoleIds={}", userId, request.getRoleIds());
        // 如果新角色列表为空，只删除现有角色，新增普通角色
        if (CollUtil.isEmpty(request.getRoleIds())) {
            // 删除用户的所有角色
            userRoleDao.deleteByUserId(userId);
            // 添加普通角色
            RoleEntity oneByRoleCode = roleDao.getOneByRoleCode(RoleEnum.USER.getRoleCode());
            UserRoleEntity userRole = UserRoleEntity.builder()
                    .userId(userId)
                    .roleId(oneByRoleCode.getId())
                    .build();
            userRoleDao.save(userRole);
            log.info("用户角色已重置：userId={}", userId);
            return Boolean.TRUE;
        }
        
        // 验证角色是否存在
        List<RoleEntity> roles = roleDao.listByIds(request.getRoleIds());
        AssertUtil.isTrue(roles.size() == request.getRoleIds().size(), "存在不存在的角色ID");
        
        // 先删除用户的所有角色
        userRoleDao.deleteByUserId(userId);
        
        // 批量插入新的用户角色关联记录
        List<UserRoleEntity> userRoleEntities = request.getRoleIds().stream()
                .map(roleId -> UserRoleEntity.builder()
                        .userId(userId)
                        .roleId(roleId)
                        .build())
                .collect(Collectors.toList());
        
        // 保存用户角色关联
        boolean success = userRoleDao.saveBatch(userRoleEntities);
        AssertUtil.isTrue(success, ResultCode.INTERNAL_SERVER_ERROR);
        
        log.info("用户角色更新成功：userId={}, 角色数量={}", userId, request.getRoleIds().size());
        return Boolean.TRUE;
    }

    /**
     * 分配角色
     * 为用户分配一个角色
     *
     * @param userId   用户ID
     * @param roleCode 角色编码
     * @return 是否成功
     */
    @Override
    public Boolean assignRole(Long userId, String roleCode) {
        log.info("分配角色：userId={}, roleCode={}", userId, roleCode);
        RoleEntity role = roleDao.getOneByRoleCode(roleCode);
        AssertUtil.notNull(role, ResultCode.ROLE_NOT_FOUND);
        // 检查用户是否已拥有该角色
        // 查询用户的角色ID列表
        List<Long> roleIds = userRoleDao.listRoleIdsByUserId(userId);
        if (roleIds.contains(role.getId())) {
            log.info("用户已拥有该角色：userId={}, roleCode={}", userId, roleCode);
            return Boolean.TRUE;
        }
        UserRoleEntity userRole = UserRoleEntity.builder()
                .userId(userId)
                .roleId(role.getId())
                .build();
        return userRoleDao.save(userRole);
    }

    /**
     * 查询用户角色列表
     * 获取用户拥有的所有角色
     * 
     * @param userId 用户ID
     * @return 角色列表
     */
    @Override
    public List<RoleResponse> getUserRoles(Long userId) {
        log.info("查询用户角色列表：userId={}", userId);
        
        // 参数校验
        AssertUtil.notNull(userId, ResultCode.BAD_REQUEST);
        
        // 查询用户的角色ID列表
        List<Long> roleIds = userRoleDao.listRoleIdsByUserId(userId);
        
        if (CollUtil.isEmpty(roleIds)) {
            log.info("用户没有分配任何角色：userId={}", userId);
            return CollUtil.newArrayList();
        }
        
        // 根据角色ID查询角色详情
        List<RoleEntity> roles = roleDao.listByIds(roleIds);
        
        // 转换为响应对象
        List<RoleResponse> roleResponses = roles.stream()
                .map(role -> BeanUtil.copyProperties(role, RoleResponse.class))
                .collect(Collectors.toList());
        
        log.info("用户角色列表查询成功：userId={}, roleCount={}", userId, roleResponses.size());
        return roleResponses;
    }
}

