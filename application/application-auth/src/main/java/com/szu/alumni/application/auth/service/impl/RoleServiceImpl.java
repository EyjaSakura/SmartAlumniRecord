package com.szu.alumni.application.auth.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.auth.service.RoleService;
import com.szu.alumni.component.aop.annotation.CacheDoubleDelete;
import com.szu.alumni.component.aop.annotation.Log;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.common.dto.role.request.CreateRoleRequest;
import com.szu.alumni.component.common.dto.role.request.RoleQueryRequest;
import com.szu.alumni.component.common.dto.role.request.UpdateRoleRequest;
import com.szu.alumni.component.common.dto.role.response.RoleResponse;
import com.szu.alumni.component.common.entity.role.RoleEntity;
import com.szu.alumni.component.common.enums.RoleEnum;
import com.szu.alumni.component.common.enums.StatusEnum;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.repository.dao.relation.RolePermissionDao;
import com.szu.alumni.component.repository.dao.relation.UserRoleDao;
import com.szu.alumni.component.repository.dao.role.RoleDao;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色服务实现类
 * 提供角色管理相关的业务逻辑
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleDao roleDao;
    private final RolePermissionDao rolePermissionDao;
    private final UserRoleDao userRoleDao;

    /**
     * 创建角色
     * 添加新的角色到系统中
     * 
     * @param request 创建角色请求
     * @return 角色响应
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @Log(module = "角色管理", action = "新增", description = "新增角色")
    public RoleResponse createRole(CreateRoleRequest request) {
        log.info("开始创建角色：roleCode={}, roleName={}", request.getRoleCode(), request.getRoleName());
        
        // 检查角色编码是否已存在
        RoleEntity existingRole = roleDao.getOneByRoleCode(request.getRoleCode());
        AssertUtil.isNull(existingRole, "角色编码已存在：" + request.getRoleCode());
        
        // 构建角色实体
        RoleEntity roleEntity = RoleEntity.builder()
                .roleCode(request.getRoleCode())
                .roleName(request.getRoleName())
                .description(request.getDescription())
                .sortOrder(ObjectUtil.defaultIfNull(request.getSortOrder(), 0))
                .status(ObjectUtil.defaultIfNull(request.getStatus(), StatusEnum.ENABLE.getCode()))
                .build();
        
        // 保存到数据库
        boolean success = roleDao.save(roleEntity);
        AssertUtil.isTrue(success, ResultCode.INTERNAL_SERVER_ERROR);
        
        log.info("角色创建成功：roleId={}, roleCode={}", roleEntity.getId(), roleEntity.getRoleCode());
        
        // 转换为响应对象
        return convertToResponse(roleEntity);
    }

    /**
     * 更新角色
     * 修改已有角色的信息
     * 
     * @param request 更新角色请求
     * @return 角色响应
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @Log(module = "角色管理", action = "更新", description = "更新角色")
    public RoleResponse updateRole(UpdateRoleRequest request) {
        log.info("开始更新角色：roleId={}, roleCode={}", request.getId(), request.getRoleCode());
        
        // 查询角色是否存在
        RoleEntity existingRole = roleDao.getById(request.getId());
        AssertUtil.notNull(existingRole, "角色不存在");
        
        // 如果角色编码发生变化，检查新编码是否已被其他角色使用
        if (!existingRole.getRoleCode().equals(request.getRoleCode())) {
            RoleEntity roleWithSameCode = roleDao.getOneByRoleCode(request.getRoleCode());
            // 检查是否存在同编码的其他角色
            AssertUtil.isTrue(
                    roleWithSameCode == null || roleWithSameCode.getId().equals(request.getId()),
                    "角色编码已被其他角色使用：" + request.getRoleCode()
            );
        }
        
        // 更新角色信息
        existingRole.setRoleCode(request.getRoleCode())
                .setRoleName(request.getRoleName())
                .setDescription(request.getDescription())
                .setSortOrder(request.getSortOrder())
                .setStatus(request.getStatus());

        // 保存到数据库
        boolean success = roleDao.updateById(existingRole);
        AssertUtil.isTrue(success, ResultCode.INTERNAL_SERVER_ERROR);
        
        log.info("角色更新成功：roleId={}, roleCode={}", existingRole.getId(), existingRole.getRoleCode());
        
        // 转换为响应对象
        return convertToResponse(existingRole);
    }

    /**
     * 删除角色
     * 删除指定ID的角色（软删除），同时删除角色关联的权限和用户关系
     * 
     * @param roleId 角色ID
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheDoubleDelete(prefix = CacheConstants.USER_PERMISSION_STRING_KEY)
    @Log(module = "角色管理", action = "删除", description = "删除角色")
    public Boolean deleteRole(Long roleId) {
        log.info("开始删除角色：roleId={}", roleId);
        
        // 检查角色是否存在
        RoleEntity role = roleDao.getById(roleId);
        AssertUtil.notNull(role, "角色不存在");
        AssertUtil.isFalse(role.getRoleCode().equals(RoleEnum.USER.getRoleCode()), ResultCode.BASE_ROLE_CANNOT_BE_DELETED);
        
        // 删除角色关联的权限
        rolePermissionDao.deleteByRoleId(roleId);
        log.info("已删除角色的权限关联：roleId={}", roleId);
        
        // 删除用户与角色的关联
        userRoleDao.deleteByRoleId(roleId);
        log.info("已删除角色的用户关联：roleId={}", roleId);

        // 软删除角色
        boolean success = roleDao.removeById(roleId);
        AssertUtil.isTrue(success, ResultCode.INTERNAL_SERVER_ERROR);
        
        log.info("角色删除成功：roleId={}", roleId);
        return Boolean.TRUE;
    }

    /**
     * 根据ID查询角色详情
     * 获取指定ID的角色详细信息
     * 
     * @param roleId 角色ID
     * @return 角色响应
     */
    @Override
    public RoleResponse getRoleById(Long roleId) {
        log.info("查询角色详情：roleId={}", roleId);
        
        // 查询角色
        RoleEntity role = roleDao.getById(roleId);
        AssertUtil.notNull(role, "角色不存在");
        
        // 转换为响应对象
        return convertToResponse(role);
    }

    /**
     * 分页查询角色列表
     * 根据条件分页查询角色列表
     * 
     * @param request 查询请求
     * @return 分页结果
     */
    @Override
    public PageResult<RoleResponse> queryRoles(RoleQueryRequest request) {
        log.info("分页查询角色列表：current={}, size={}", request.getCurrent(), request.getSize());
        
        // 构建分页对象
        Page<RoleEntity> page = new Page<>(request.getCurrent(), request.getSize());
        
        // 调用RoleDao的查询方法
        Page<RoleEntity> resultPage = roleDao.queryRoles(page,request);
        
        // 转换为响应对象
        List<RoleResponse> roleResponses = resultPage.getRecords().stream()
                .map(this::convertToResponse)
                .toList();
        
        log.info("角色列表查询成功：total={}, records={}", resultPage.getTotal(), roleResponses.size());
        
        // 构建分页结果
        return new PageResult<>(roleResponses, resultPage.getTotal(), resultPage.getCurrent(), resultPage.getSize());
    }

    /**
     * 查询所有角色列表（不分页）
     * 获取所有启用状态的角色
     * 
     * @return 角色列表
     */
    @Override
    public List<RoleResponse> listAllRoles() {
        log.info("查询所有角色列表");
        
        // 查询所有启用状态的角色
        List<RoleEntity> roles = roleDao.listAll();

        // 转换为响应对象
        List<RoleResponse> roleResponses = roles.stream()
                .map(this::convertToResponse)
                .toList();
        
        log.info("角色列表查询成功：total={}", roleResponses.size());
        return roleResponses;
    }

    /**
     * 将角色实体转换为响应对象
     * 
     * @param roleEntity 角色实体
     * @return 角色响应
     */
    private RoleResponse convertToResponse(RoleEntity roleEntity) {
        // 使用 BeanUtil 进行属性拷贝
        return BeanUtil.copyProperties(roleEntity, RoleResponse.class);
    }
}

