package com.szu.alumni.framework.excel.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/1 22:54
 */
/**
 * 字典类型属性注解
 * 标注在Excel实体类的字段上，用于自动映射字典值
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DictTypeProperty {
    /**
     * 字典类型
     */
    String value();
}
