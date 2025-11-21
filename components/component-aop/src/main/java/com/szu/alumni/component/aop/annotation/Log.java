package com.szu.alumni.component.aop.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * 用于标记需要记录操作日志的方法
 * <p>
 * 使用示例：
 * <pre>
 * // 记录删除用户操作
 * {@code @Log(module = "用户管理", action = "删除", description = "删除用户：#{#userId}")}
 * public Boolean deleteUser(Long userId) {
 *     // 业务逻辑
 * }
 *
 * // 记录修改权限操作
 * {@code @Log(module = "权限管理", action = "修改", description = "修改角色权限：#{#roleId}")}
 * public Boolean updateRolePermissions(Long roleId, List<Long> permissionIds) {
 *     // 业务逻辑
 * }
 * </pre>
 *
 * @author SmartAlumniRecord
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

    /**
     * 功能模块
     * 如：用户管理、班级管理、活动管理、权限管理
     *
     * @return 功能模块名称
     */
    String module();

    /**
     * 操作类型
     * 如：新增、修改、删除、导出、登录、审核、授权
     *
     * @return 操作类型
     */
    String action();

    /**
     * 操作描述
     * 支持简单的SpEL表达式，如 "删除用户：#{#userId}"
     * 如果不填写，将自动生成：模块 + 操作类型
     *
     * @return 操作描述
     */
    String description() default "";

    /**
     * 是否保存请求参数
     * 默认true，设置为false可跳过参数记录（适用于参数过大或敏感的场景）
     *
     * @return 是否保存请求参数
     */
    boolean saveParams() default true;

    /**
     * 是否保存响应结果
     * 默认false，设置为true可记录方法返回值（适用于需要审计返回值的场景）
     *
     * @return 是否保存响应结果
     */
    boolean saveResult() default false;
}

