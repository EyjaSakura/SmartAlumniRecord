package com.szu.alumni.framework.base.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.response.ResultCode;

import java.util.Collection;

/**
 * 断言工具类
 * 用于业务逻辑中的条件判断，不满足条件时抛出业务异常
 * 
 * @author SmartAlumniRecord
 */
public class AssertUtil {

    /**
     * 断言条件为真，否则抛出异常
     *
     * @param condition 条件
     * @param message   错误消息
     */
    public static void isTrue(boolean condition, String message) {
        if (!condition) {
            throw new BusinessException(message);
        }
    }

    /**
     * 断言条件为真，否则抛出异常
     *
     * @param condition  条件
     * @param resultCode 结果码
     */
    public static void isTrue(boolean condition, ResultCode resultCode) {
        if (!condition) {
            throw new BusinessException(resultCode);
        }
    }

    /**
     * 断言条件为真，否则抛出异常
     *
     * @param condition  条件
     * @param resultCode 结果码
     * @param message 错误消息
     */
    public static void isTrue(boolean condition, ResultCode resultCode, String message) {
        if (!condition) {
            throw new BusinessException(resultCode, message);
        }
    }

    /**
     * 断言条件为假，否则抛出异常
     *
     * @param condition 条件
     * @param resultCode   错误消息
     */
    public static void isFalse(boolean condition, ResultCode resultCode) {
        if (condition) {
            throw new BusinessException(resultCode);
        }
    }

    /**
     * 断言条件为假，否则抛出异常
     *
     * @param condition 条件
     * @param resultCode   错误消息
     * @param message 错误消息
     */
    public static void isFalse(boolean condition, ResultCode resultCode, String message) {
        if (condition) {
            throw new BusinessException(resultCode, message);
        }
    }

    /**
     * 断言对象不为空，否则抛出异常
     *
     * @param obj     对象
     * @param message 错误消息
     */
    public static void notNull(Object obj, String message) {
        if (ObjectUtil.isNull(obj)) {
            throw new BusinessException(message);
        }
    }

    /**
     * 断言对象不为空，否则抛出异常
     *
     * @param obj        对象
     * @param resultCode 结果码
     */
    public static void notNull(Object obj, ResultCode resultCode) {
        if (ObjectUtil.isNull(obj)) {
            throw new BusinessException(resultCode);
        }
    }

    /**
     * 断言对象不为空，否则抛出异常
     *
     * @param obj        对象
     * @param resultCode 结果码
     */
    public static void notNull(Object obj, ResultCode resultCode, String message) {
        if (ObjectUtil.isNull(obj)) {
            throw new BusinessException(resultCode, message);
        }
    }

    /**
     * 断言对象为空，否则抛出异常
     *
     * @param obj     对象
     * @param message 错误消息
     */
    public static void isNull(Object obj, String message) {
        if (ObjectUtil.isNotNull(obj)) {
            throw new BusinessException(message);
        }
    }

    /**
     * 断言对象为空，否则抛出异常
     *
     * @param obj     对象
     * @resultCode resultCode 错误码
     */
    public static void isNull(Object obj, ResultCode resultCode) {
        if (ObjectUtil.isNotNull(obj)) {
            throw new BusinessException(resultCode);
        }
    }

    /**
     * 断言字符串不为空，否则抛出异常
     *
     * @param str     字符串
     * @param message 错误消息
     */
    public static void notBlank(String str, String message) {
        if (StrUtil.isBlank(str)) {
            throw new BusinessException(message);
        }
    }

    /**
     * 断言字符串为空，否则抛出异常
     *
     * @param str     字符串
     * @param message 错误消息
     */
    public static void isBlank(String str, String message) {
        if (StrUtil.isNotBlank(str)) {
            throw new BusinessException(message);
        }
    }

    /**
     * 断言集合不为空，否则抛出异常
     *
     * @param collection 集合
     * @param message    错误消息
     */
    public static void notEmpty(Collection<?> collection, String message) {
        if (CollUtil.isEmpty(collection)) {
            throw new BusinessException(message);
        }
    }

    /**
     * 断言集合不为空，否则抛出异常
     *
     * @param collection 集合
     * @param resultCode 结果码
     */
    public static void notEmpty(Collection<?> collection, ResultCode resultCode) {
        if (CollUtil.isEmpty(collection)) {
            throw new BusinessException(resultCode);
        }
    }

    /**
     * 断言集合为空，否则抛出异常
     *
     * @param collection 集合
     * @param message    错误消息
     */
    public static void isEmpty(Collection<?> collection, String message) {
        if (CollUtil.isNotEmpty(collection)) {
            throw new BusinessException(message);
        }
    }

    /**
     * 断言两个对象相等，否则抛出异常
     *
     * @param obj1    对象1
     * @param obj2    对象2
     * @param message 错误消息
     */
    public static void equals(Object obj1, Object obj2, String message) {
        if (!ObjectUtil.equal(obj1, obj2)) {
            throw new BusinessException(message);
        }
    }

    /**
     * 断言两个对象不相等，否则抛出异常
     *
     * @param obj1    对象1
     * @param obj2    对象2
     * @param message 错误消息
     */
    public static void notEquals(Object obj1, Object obj2, String message) {
        if (ObjectUtil.equal(obj1, obj2)) {
            throw new BusinessException(message);
        }
    }
}

