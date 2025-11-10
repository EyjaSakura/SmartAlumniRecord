package com.szu.alumni.component.auth.annotation;

import java.lang.annotation.*;

/**
 * 权限校验注解
 * 用于标注需要进行权限校验的方法
 * 权限标识对应数据库 tb_permission 表的 permission_code 字段
 * 
 * 使用示例：
 * @RequirePermission("post:create")
 * public void createPost() { ... }
 * 
 * @RequirePermission(value = {"post:update", "post:delete"}, logical = Logical.OR)
 * public void updatePost() { ... }
 * 
 * @author SmartAlumniRecord
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {

    /**
     * 权限标识
     * 对应 PermissionEntity.permissionCode
     * 可以指定多个权限，配合 logical 属性使用
     * 
     * @return 权限标识数组
     */
    String[] value();

    /**
     * 多个权限之间的逻辑关系
     * 默认为 AND（需要拥有所有权限）
     * 
     * @return 逻辑关系
     */
    Logical logical() default Logical.AND;

    /**
     * 逻辑枚举
     */
    enum Logical {
        /**
         * 且（需要拥有所有权限）
         */
        AND,
        
        /**
         * 或（只需要拥有其中一个权限即可）
         */
        OR
    }
}

