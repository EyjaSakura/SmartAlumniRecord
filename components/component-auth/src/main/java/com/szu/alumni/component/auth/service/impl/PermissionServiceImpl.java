package com.szu.alumni.component.auth.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.szu.alumni.component.auth.service.PermissionService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.auth.response.PermissionTreeNodeResponse;
import com.szu.alumni.component.common.entity.permission.PermissionEntity;
import com.szu.alumni.component.common.entity.relation.RolePermissionEntity;
import com.szu.alumni.component.common.enums.StatusEnum;
import com.szu.alumni.component.repository.dao.permission.PermissionDao;
import com.szu.alumni.component.repository.dao.relation.RolePermissionDao;
import com.szu.alumni.component.repository.dao.relation.UserRoleDao;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 权限服务实现类
 * 提供权限管理相关的业务逻辑
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionDao permissionDao;
    private final RolePermissionDao rolePermissionDao;
    private final UserRoleDao userRoleDao;
    private final RedisClient redisClient;

    /**
     * 给角色授权
     * 将指定的权限分配给角色
     * 
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean grantPermissionsToRole(Long roleId, List<Long> permissionIds) {
        // 参数校验
        AssertUtil.notNull(roleId, ResultCode.BAD_REQUEST);
        AssertUtil.notEmpty(permissionIds, ResultCode.BAD_REQUEST);
        
        // 查询角色已有的权限ID
        List<Long> existingPermissionIds = rolePermissionDao.listPermissionIdsByRoleId(roleId);
        
        // 过滤掉已经存在的权限，只添加新权限
        List<Long> newPermissionIds = permissionIds.stream()
                .filter(permissionId -> !existingPermissionIds.contains(permissionId))
                .collect(Collectors.toList());
        
        if (CollUtil.isEmpty(newPermissionIds)) {
            log.info("角色已拥有所有指定权限，无需重复授权：roleId={}", roleId);
            return Boolean.TRUE;
        }
        
        // 批量插入角色权限关联记录
        List<RolePermissionEntity> rolePermissionEntities = newPermissionIds.stream()
                .map(permissionId -> RolePermissionEntity.builder()
                        .roleId(roleId)
                        .permissionId(permissionId)
                        .build())
                .collect(Collectors.toList());
        
        boolean success = rolePermissionDao.saveBatch(rolePermissionEntities);
        AssertUtil.isTrue(success, ResultCode.INTERNAL_SERVER_ERROR);
        
        log.info("角色授权成功：roleId={}, 新增权限数量={}", roleId, newPermissionIds.size());
        return Boolean.TRUE;
    }

    /**
     * 给角色取消授权
     * 移除角色的指定权限
     * 
     * @param roleId 角色ID
     * @param permissionIds 权限ID列表
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean revokePermissionsFromRole(Long roleId, List<Long> permissionIds) {
        // 参数校验
        AssertUtil.notNull(roleId, ResultCode.BAD_REQUEST);
        AssertUtil.notEmpty(permissionIds, ResultCode.BAD_REQUEST);
        
        // 删除角色权限关联记录
        boolean success = rolePermissionDao.lambdaUpdate()
                .eq(RolePermissionEntity::getRoleId, roleId)
                .in(RolePermissionEntity::getPermissionId, permissionIds)
                .remove();
        
        log.info("角色取消授权成功：roleId={}, 移除权限数量={}", roleId, permissionIds.size());
        return success;
    }

    /**
     * 查询角色权限树
     * 获取角色拥有的所有权限，以树形结构返回
     * 
     * @param roleId 角色ID
     * @return 权限树节点列表
     */
    @Override
    public List<PermissionTreeNodeResponse> getRolePermissionTree(Long roleId) {
        // 参数校验
        AssertUtil.notNull(roleId, ResultCode.BAD_REQUEST);
        
        // 查询角色拥有的权限ID列表
        List<Long> permissionIds = rolePermissionDao.listPermissionIdsByRoleId(roleId);
        
        if (CollUtil.isEmpty(permissionIds)) {
            log.info("角色暂无权限：roleId={}", roleId);
            return new ArrayList<>();
        }
        
        // 查询权限详细信息
        List<PermissionEntity> permissions = permissionDao.lambdaQuery()
                .in(PermissionEntity::getId, permissionIds)
                .eq(PermissionEntity::getStatus, StatusEnum.ENABLE.getCode())
                .orderByAsc(PermissionEntity::getSortOrder)
                .list();
        
        // 构建权限树
        return buildPermissionTree(permissions);
    }

    /**
     * 根据用户ID查询权限树
     * 获取用户所有角色拥有的权限，以树形结构返回
     * 
     * @param userId 用户ID
     * @return 权限树节点列表
     */
    @Override
    public List<PermissionTreeNodeResponse> getUserPermissionTree(Long userId) {
        // 参数校验
        AssertUtil.notNull(userId, ResultCode.BAD_REQUEST);
        
        // 查询用户拥有的角色ID列表
        List<Long> roleIds = userRoleDao.listRoleIdsByUserId(userId);
        
        if (CollUtil.isEmpty(roleIds)) {
            log.info("用户暂无角色：userId={}", userId);
            return new ArrayList<>();
        }
        
        // 查询所有角色拥有的权限ID列表（去重）
        Set<Long> permissionIdSet = new HashSet<>();
        for (Long roleId : roleIds) {
            List<Long> permissionIds = rolePermissionDao.listPermissionIdsByRoleId(roleId);
            permissionIdSet.addAll(permissionIds);
        }
        
        if (CollUtil.isEmpty(permissionIdSet)) {
            log.info("用户的角色暂无权限：userId={}, roleIds={}", userId, roleIds);
            return new ArrayList<>();
        }
        
        // 查询权限详细信息
        List<PermissionEntity> permissions = permissionDao.lambdaQuery()
                .in(PermissionEntity::getId, permissionIdSet)
                .eq(PermissionEntity::getStatus, StatusEnum.ENABLE.getCode())
                .orderByAsc(PermissionEntity::getSortOrder)
                .list();
        
        // 构建权限树
        return buildPermissionTree(permissions);
    }

    /**
     * 通过权限树获取所有权限标识，用英文逗号连接
     * 递归遍历权限树，提取所有的 permissionCode
     * 
     * @param permissionTree 权限树节点列表
     * @return 权限标识字符串，用英文逗号分隔（如："post:create,post:update,user:list"）
     */
    @Override
    public Set<String> getPermissionsByPermissionTree(List<PermissionTreeNodeResponse> permissionTree) {
        if (CollUtil.isEmpty(permissionTree)) {
            return Collections.emptySet();
        }

        // 使用Set存储权限标识，避免重复
        Set<String> permissionCodes = new HashSet<>();
        
        // 递归提取所有权限标识
        extractPermissionCodes(permissionTree, permissionCodes);

        return permissionCodes;
    }

    @Override
    public Set<String> getPermissionsByUserId(Long userId) {
        Set<String> permissionCodes =redisClient.get(CacheConstants.getUserPermissionCacheKey(userId), new TypeReference<>() {});
        if(ObjectUtil.isEmpty(permissionCodes)){
            List<PermissionTreeNodeResponse> userPermissionTree = getUserPermissionTree(userId);
            permissionCodes = getPermissionsByPermissionTree(userPermissionTree);
        }
        return permissionCodes;
    }

    @Override
    public boolean hasAnyPermission(Long userId, String[] permissionCodes) {
        // 获取用户权限标识
        Set<String> permissionsByUserId = getPermissionsByUserId(userId);
        // 遍历需要检查的权限数组，判断是否有任意一个在用户权限集合中
        for (String permission : permissionCodes) {
            if (permissionsByUserId.contains(permission)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean hasAllPermissions(Long userId, String[] permissionCodes) {
        // 获取用户权限标识
        Set<String> permissionsByUserId = getPermissionsByUserId(userId);
        for (String permission : permissionCodes) {
            if (!permissionsByUserId.contains(permission)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 递归提取权限树中的所有权限标识
     * 
     * @param permissionTree 权限树节点列表
     * @param permissionCodes 权限标识集合（用于存储结果）
     */
    private void extractPermissionCodes(List<PermissionTreeNodeResponse> permissionTree, Set<String> permissionCodes) {
        if (CollUtil.isEmpty(permissionTree)) {
            return;
        }

        for (PermissionTreeNodeResponse node : permissionTree) {
            // 添加当前节点的权限标识
            if (node.getPermissionCode() != null) {
                permissionCodes.add(node.getPermissionCode());
            }

            // 递归处理子节点
            if (CollUtil.isNotEmpty(node.getChildren())) {
                extractPermissionCodes(node.getChildren(), permissionCodes);
            }
        }
    }

    /**
     * 构建权限树
     * 将权限列表转换为树形结构
     * 
     * @param permissions 权限列表
     * @return 权限树节点列表（顶级节点）
     */
    private List<PermissionTreeNodeResponse> buildPermissionTree(List<PermissionEntity> permissions) {
        if (CollUtil.isEmpty(permissions)) {
            return new ArrayList<>();
        }
        
        // 将所有权限转换为DTO
        Map<Long, PermissionTreeNodeResponse> nodeMap = new HashMap<>();
        for (PermissionEntity permission : permissions) {
            PermissionTreeNodeResponse node = convertToTreeNode(permission);
            nodeMap.put(permission.getId(), node);
        }
        
        // 构建树形结构
        List<PermissionTreeNodeResponse> rootNodes = new ArrayList<>();
        for (PermissionTreeNodeResponse node : nodeMap.values()) {
            // 如果parentId为0或null，则为顶级节点
            if (node.getParentId() == null || node.getParentId() == 0) {
                rootNodes.add(node);
            } else {
                // 否则，将节点添加到父节点的children中
                PermissionTreeNodeResponse parentNode = nodeMap.get(node.getParentId());
                if (parentNode != null) {
                    parentNode.getChildren().add(node);
                } else {
                    // 如果父节点不存在（可能是权限不全），则作为顶级节点
                    rootNodes.add(node);
                }
            }
        }
        
        // 按照sortOrder排序
        sortPermissionTree(rootNodes);
        
        return rootNodes;
    }

    /**
     * 对权限树进行排序（递归）
     * 按照sortOrder字段升序排列
     * 
     * @param nodes 权限树节点列表
     */
    private void sortPermissionTree(List<PermissionTreeNodeResponse> nodes) {
        if (CollUtil.isEmpty(nodes)) {
            return;
        }
        
        // 对当前层级排序
        nodes.sort(Comparator.comparing(PermissionTreeNodeResponse::getSortOrder, 
                Comparator.nullsLast(Comparator.naturalOrder())));
        
        // 递归对子节点排序
        for (PermissionTreeNodeResponse node : nodes) {
            if (CollUtil.isNotEmpty(node.getChildren())) {
                sortPermissionTree(node.getChildren());
            }
        }
    }

    /**
     * 将权限实体转换为树节点DTO
     * 
     * @param permission 权限实体
     * @return 权限树节点DTO
     */
    private PermissionTreeNodeResponse convertToTreeNode(PermissionEntity permission) {
        return PermissionTreeNodeResponse.builder()
                .id(permission.getId())
                .parentId(permission.getParentId())
                .permissionCode(permission.getPermissionCode())
                .permissionName(permission.getPermissionName())
                .permissionType(permission.getPermissionType())
                .url(permission.getUrl())
                .method(permission.getMethod())
                .description(permission.getDescription())
                .sortOrder(permission.getSortOrder())
                .children(new ArrayList<>())
                .build();
    }
}

