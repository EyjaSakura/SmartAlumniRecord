package com.szu.alumni.framework.excel.annotation;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 14:23
 */

import org.springframework.core.annotation.AliasFor;
import org.springframework.web.bind.annotation.ValueConstants;

import java.lang.annotation.*;

/**
 * Excel请求参数注解
 * 标注在Controller方法的List参数上，自动将上传的Excel文件转换为Java对象列表
 * 使用示例：
 * public Result importUsers(@RequestExcel List<UserExcelVo> userList)
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequestExcel {

    /**
     * 上传的文件参数名，默认为"file"
     * 同name()属性
     */
    @AliasFor("name")
    String value() default "file";

    /**
     * 上传的文件参数名，默认为"file"
     * 同value()属性
     */
    @AliasFor("value")
    String name() default "file";

    /**
     * 是否必填，默认true
     * 如果为true且文件不存在，则抛出异常
     */
    boolean required() default true;

    /**
     * Excel Sheet索引，默认为0（第一个Sheet）
     * 仅在未指定sheetName时生效
     */
    int sheetIndex() default 0;

    /**
     * Excel Sheet名称，优先于sheetIndex
     * 如果指定了sheetName，则忽略sheetIndex
     */
    String sheetName() default "";

    /**
     * 表头行数，默认为1
     * 如果表头有多行，可设置为对应行数
     */
    int headRowNumber() default 1;
}
