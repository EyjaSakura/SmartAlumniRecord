package com.szu.alumni.framework.auth.annotation;

import java.lang.annotation.*;

/**
 * 需要权限注解
 * 标注在方法或类上，表示需要特定权限才能访问
 * 
 * @author SmartAlumniRecord
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {

    /**
     * 需要的权限标识
     */
    String value();
}

