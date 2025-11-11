package com.szu.alumni.component.auth.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.szu.alumni.component.auth.service.UserRoleService;
import com.szu.alumni.component.common.dto.role.response.RoleResponse;
import com.szu.alumni.component.common.dto.user.request.AssignRolesRequest;
import com.szu.alumni.component.common.dto.user.request.RemoveRolesRequest;
import com.szu.alumni.component.common.dto.user.request.UpdateUserRolesRequest;
import com.szu.alumni.component.common.entity.relation.UserRoleEntity;
import com.szu.alumni.component.common.entity.role.RoleEntity;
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
     * 给用户分配角色
     * 添加用户的角色（不会删除原有角色）
     * 
     * @param request 分配角色请求
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean assignRoles(AssignRolesRequest request) {
        log.info("开始给用户分配角色：userId={}, roleIds={}", request.getUserId(), request.getRoleIds());
        
        // 参数校验
        AssertUtil.notNull(request.getUserId(), ResultCode.BAD_REQUEST);
        AssertUtil.notEmpty(request.getRoleIds(), ResultCode.BAD_REQUEST);
        
        // 验证角色是否存在
        List<RoleEntity> roles = roleDao.listByIds(request.getRoleIds());
        AssertUtil.isTrue(
                roles.size() == request.getRoleIds().size(),
                "存在不存在的角色ID"
        );
        
        // 查询用户已有的角色ID
        List<Long> existingRoleIds = userRoleDao.listRoleIdsByUserId(request.getUserId());
        
        // 过滤掉已经存在的角色，只添加新角色
        List<Long> newRoleIds = request.getRoleIds().stream()
                .filter(roleId -> !existingRoleIds.contains(roleId))
                .collect(Collectors.toList());
        
        if (CollUtil.isEmpty(newRoleIds)) {
            log.info("用户已拥有所有指定角色，无需重复分配：userId={}", request.getUserId());
            return Boolean.TRUE;
        }
        
        // 批量插入用户角色关联记录
        List<UserRoleEntity> userRoleEntities = newRoleIds.stream()
                .map(roleId -> UserRoleEntity.builder()
                        .userId(request.getUserId())
                        .roleId(roleId)
                        .build())
                .collect(Collectors.toList());
        
        // 保存用户角色关联
        boolean success = userRoleDao.saveBatch(userRoleEntities);
        AssertUtil.isTrue(success, ResultCode.INTERNAL_SERVER_ERROR);
        
        log.info("用户角色分配成功：userId={}, 新增角色数量={}", request.getUserId(), newRoleIds.size());
        return Boolean.TRUE;
    }

    /**
     * 移除用户角色
     * 移除用户的指定角色
     * 
     * @param request 移除角色请求
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeRoles(RemoveRolesRequest request) {
        log.info("开始移除用户角色：userId={}, roleIds={}", request.getUserId(), request.getRoleIds());
        
        // 参数校验
        AssertUtil.notNull(request.getUserId(), ResultCode.BAD_REQUEST);
        AssertUtil.notEmpty(request.getRoleIds(), ResultCode.BAD_REQUEST);
        
        // 删除用户角色关联
        boolean success = userRoleDao.lambdaUpdate()
                .eq(UserRoleEntity::getUserId, request.getUserId())
                .in(UserRoleEntity::getRoleId, request.getRoleIds())
                .remove();
        
        log.info("用户角色移除成功：userId={}, roleIds={}, result={}", 
                request.getUserId(), request.getRoleIds(), success);
        
        return Boolean.TRUE;
    }

    /**
     * 更新用户角色（覆盖式更新）
     * 先清空用户现有角色，再分配新角色
     * 
     * @param userId 用户ID
     * @param request 更新用户角色请求
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateUserRoles(Long userId, UpdateUserRolesRequest request) {
        log.info("开始更新用户角色（覆盖式）：userId={}, newRoleIds={}", userId, request.getRoleIds());
        
        // 参数校验
        AssertUtil.notNull(userId, ResultCode.BAD_REQUEST);
        AssertUtil.notNull(request.getRoleIds(), ResultCode.BAD_REQUEST);
        
        // 如果新角色列表为空，只删除现有角色
        if (CollUtil.isEmpty(request.getRoleIds())) {
            // 删除用户的所有角色
            userRoleDao.deleteByUserId(userId);
            log.info("用户角色已清空：userId={}", userId);
            return Boolean.TRUE;
        }
        
        // 验证角色是否存在
        List<RoleEntity> roles = roleDao.listByIds(request.getRoleIds());
        AssertUtil.isTrue(
                roles.size() == request.getRoleIds().size(),
                "存在不存在的角色ID"
        );
        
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

