package com.szu.alumni.component.aop.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 积分操作注解
 * value 直接声明积分规则 actionCode，切面按该值查询积分规则并执行积分逻辑。
 *
 * @author SmartAlumniRecord
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ScoreOperation {

    /**
     * 积分规则 actionCode（例如：post、comment、manual_adjust）
     *
     * @return actionCode
     */
    String value();
}

