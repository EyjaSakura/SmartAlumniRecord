package com.szu.alumni.component.auth.utils;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.fasterxml.jackson.core.type.TypeReference;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.template.CacheAsyncHelper;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.entity.permission.PermissionEntity;
import com.szu.alumni.component.repository.dao.permission.PermissionDao;
import com.szu.alumni.component.repository.dao.relation.RolePermissionDao;
import com.szu.alumni.component.repository.dao.relation.UserRoleDao;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PermissionUtil {
    private final PermissionDao permissionDao;
    private final RolePermissionDao rolePermissionDao;
    private final UserRoleDao userRoleDao;
    private final RedisClient redisClient;
    private final CacheAsyncHelper cacheAsyncHelper;

    /**
     * 通过用户id获取权限标识
     */
    public Set<String> getPermissions(Long userId) {
        // 获取缓存
        String key = CacheConstants.getUserPermissionCacheKey(userId);
        Set<String> permissionCodes =redisClient.get(key, new TypeReference<>() {});
        if(ObjectUtils.isNotEmpty(permissionCodes)){
            return permissionCodes;
        }
        // 获取角色ids
        List<Long> roleIds = userRoleDao.listRoleIdsByUserId(userId);
        if (roleIds == null || roleIds.isEmpty()) {
            Set<String> empty = Set.of();
            cacheAsyncHelper.delayExecute(() -> redisClient.set(key, empty, 60 * 60 * 24), 0L);
            return empty;
        }
        // 获取权限ids
        List<Long> permissionIds = rolePermissionDao.listPermissionIdsByRoleIds(roleIds);
        if (permissionIds == null || permissionIds.isEmpty()) {
            Set<String> empty = Set.of();
            cacheAsyncHelper.delayExecute(() -> redisClient.set(key, empty, 60 * 60 * 24), 0L);
            return empty;
        }
        // 获取权限
        List<PermissionEntity> permissionEntities = permissionDao.listByIds(permissionIds);
        // 获取权限code
        Set<String> collect = permissionEntities.stream()
                .map(PermissionEntity::getPermissionCode)
                .collect(Collectors.toSet());
        // 异步缓存
        cacheAsyncHelper.delayExecute(() -> redisClient.set(key, collect, 60 * 60 * 24), 0L);
        return collect;
    }

    /**
     * 判断用户是否拥有任意一个权限
     */
    public boolean hasAnyPermission(Long userId, String[] permissionCodes) {
        // 获取用户权限标识
        Set<String> permissionsByUserId = getPermissions(userId);
        // 遍历需要检查的权限数组，判断是否有任意一个在用户权限集合中
        for (String permission : permissionCodes) {
            if (permissionsByUserId.contains(permission)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断用户是否拥有所有权限
     */
    public boolean hasAllPermissions(Long userId, String[] permissionCodes) {
        // 获取用户权限标识
        Set<String> permissionsByUserId = getPermissions(userId);
        for (String permission : permissionCodes) {
            if (!permissionsByUserId.contains(permission)) {
                return false;
            }
        }
        return true;
    }
}
