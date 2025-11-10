package com.szu.alumni.component.auth.example;

import com.szu.alumni.component.auth.annotation.RequirePermission;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.response.Result;
import com.szu.alumni.framework.base.response.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 权限注解使用示例
 * 本类演示了 @RequirePermission 注解的各种使用方式
 * 
 * 注意：这只是示例代码，不是实际的Controller
 * 
 * @author SmartAlumniRecord
 */
@RestController
@RequestMapping("/api/example")
@RequiredArgsConstructor
public class PermissionUsageExample {

    private final PermissionCacheService permissionCacheService;

    // ==================== 场景1：单个权限校验 ====================

    /**
     * 示例1：单个权限校验
     * 只有拥有 post:create 权限的用户才能访问
     */
    @PostMapping("/posts")
    @RequirePermission("post:create")
    public Result<String> createPost() {
        return Result.success("帖子创建成功");
    }

    // ==================== 场景2：多个权限AND校验 ====================

    /**
     * 示例2：多个权限AND校验
     * 必须同时拥有 post:delete 和 post:manage 权限才能访问
     */
    @DeleteMapping("/posts/{id}")
    @RequirePermission(value = {"post:delete", "post:manage"}, logical = RequirePermission.Logical.AND)
    public Result<String> deletePost(@PathVariable Long id) {
        return Result.success("帖子删除成功");
    }

    // ==================== 场景3：多个权限OR校验 ====================

    /**
     * 示例3：多个权限OR校验
     * 拥有 post:update 或 post:manage 之一即可访问
     */
    @PutMapping("/posts/{id}")
    @RequirePermission(value = {"post:update", "post:manage"}, logical = RequirePermission.Logical.OR)
    public Result<String> updatePost(@PathVariable Long id) {
        return Result.success("帖子更新成功");
    }

    // ==================== 场景4：手动权限检查 ====================

    /**
     * 示例4：手动检查权限
     * 在业务逻辑中手动检查权限
     */
    @PostMapping("/posts/{id}/complex")
    public Result<String> complexOperation(@PathVariable Long id) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();

        // 检查单个权限
        if (permissionCacheService.hasPermission(userId, "post:create")) {
            // 有权限的业务逻辑
            return Result.success("操作成功");
        }

        // 检查多个权限（OR逻辑）
        if (permissionCacheService.hasAnyPermission(userId, "post:update", "post:manage")) {
            // 拥有任意一个权限
            return Result.success("操作成功");
        }

        // 检查多个权限（AND逻辑）
        if (permissionCacheService.hasAllPermissions(userId, "post:delete", "post:manage")) {
            // 必须拥有所有权限
            return Result.success("操作成功");
        }

        // 无权限
        throw new BusinessException(ResultCode.FORBIDDEN);
    }

    // ==================== 场景5：类级别权限控制 ====================

    /**
     * 整个内部类都需要 admin:access 权限
     */
    @RestController
    @RequestMapping("/api/example/admin")
    @RequirePermission("admin:access")
    public static class AdminExampleController {

        /**
         * 继承类级别的权限要求
         */
        @GetMapping("/users")
        public Result<String> listUsers() {
            return Result.success("用户列表");
        }

        /**
         * 需要额外的权限
         * 必须同时满足类级别（admin:access）和方法级别（admin:user:delete）的权限
         */
        @DeleteMapping("/users/{id}")
        @RequirePermission("admin:user:delete")
        public Result<String> deleteUser(@PathVariable Long id) {
            return Result.success("用户删除成功");
        }
    }

    // ==================== 场景6：清除权限缓存 ====================

    /**
     * 示例6：更新用户角色后清除权限缓存
     */
    @PostMapping("/users/{userId}/roles")
    @RequirePermission("user:role:update")
    public Result<String> updateUserRole(@PathVariable Long userId) {
        // 业务逻辑：更新用户角色
        // ...

        // 清除权限缓存，用户下次访问时会重新加载权限
        permissionCacheService.clearUserPermissions(userId);

        return Result.success("用户角色更新成功，权限缓存已清除");
    }

    // ==================== 场景7：获取当前用户信息 ====================

    /**
     * 示例7：获取当前登录用户信息
     */
    @GetMapping("/current-user")
    public Result<String> getCurrentUser() {
        // 从UserContextHolder获取当前用户信息
        Long userId = UserContextHolder.getUserId();
        String username = UserContextHolder.getUsername();

        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        return Result.success("当前用户：" + username + "（ID: " + userId + "）");
    }
}

