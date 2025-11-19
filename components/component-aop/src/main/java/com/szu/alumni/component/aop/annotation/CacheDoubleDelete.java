package com.szu.alumni.component.aop.annotation;

import java.lang.annotation.*;

/**
 * 缓存双删注解
 * 用于在方法执行前后删除缓存，解决缓存与数据库一致性问题
 * <p>
 * 执行流程：
 * 1. 第一次删除缓存（同步）
 * 2. 执行目标方法（数据库更新）
 * 3. 延迟后再次删除缓存（异步）
 * <p>
 * 使用示例：
 * <pre>
 * // 删除前缀匹配的所有key
 * {@code @CacheDoubleDelete(prefix = "alumni:user:permission:")}
 * public Boolean grantPermissionsToRole(Long roleId, List<Long> permissionIds) {
 *     // 业务逻辑
 * }
 *
 * // 删除单个key（支持SpEL表达式）
 * {@code @CacheDoubleDelete(key = "user:#{#userId}")}
 * public Boolean updateUser(Long userId, UserDTO userDTO) {
 *     // 业务逻辑
 * }
 *
 * // 删除多个key
 * {@code @CacheDoubleDelete(keys = {"user:#{#userId}", "user:profile:#{#userId}"})}
 * public Boolean updateUserProfile(Long userId, ProfileDTO profile) {
 *     // 业务逻辑
 * }
 * </pre>
 *
 * @author SmartAlumniRecord
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CacheDoubleDelete {

    /**
     * 单个缓存key（支持SpEL表达式）
     * 示例：
     * - "user:#{#userId}"
     * - "user:permission:#{#roleId}"
     * 
     * @return 缓存key
     */
    String key() default "";

    /**
     * 多个缓存key（支持SpEL表达式）
     * 示例：{"user:#{#userId}", "order:#{#orderId}"}
     * 
     * @return 缓存key数组
     */
    String[] keys() default {};

    /**
     * 缓存key前缀（批量删除）
     * 当指定prefix时，会删除所有匹配该前缀的key
     * 优先级：prefix > keys > key
     * 
     * @return 缓存key前缀
     */
    String prefix() default "";

    /**
     * 延迟删除时间（毫秒）
     * 默认500ms，根据业务场景调整
     * 一般设置为主从同步延迟时间 + 读数据业务逻辑执行时间
     * 
     * @return 延迟时间（毫秒）
     */
    long delayMillis() default 500L;

    /**
     * 是否启用缓存双删
     * 可通过配置文件动态控制
     * 
     * @return 是否启用
     */
    boolean enabled() default true;
}

