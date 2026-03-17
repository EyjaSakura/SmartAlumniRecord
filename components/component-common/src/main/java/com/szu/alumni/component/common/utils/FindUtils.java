package com.szu.alumni.component.common.utils;

import java.util.List;

/**
 * 查找工具类
 */
public final class FindUtils {
    FindUtils() {}

    /**
     * 获取第一个非空的值
     * @param values 值
     * @return 第一个非空的值
     * @param <T> 泛型
     */
    @SafeVarargs
    public static <T> T firstNonNull(T... values) {
        if (values == null) {
            return null;
        }
        for (T value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    /**
     * 获取第一个非空的String值
     */
    public static String firstNonEmpty(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (value != null && !value.isEmpty()) {
                return value;
            }
        }
        return null;
    }

    /**
     * 字符串截断
     */
    public static String truncate(String str, int length) {
        return str.length() > length ? str.substring(0, length) : str;
    }

    /**
     * 截取子集合
     */
    public static <T> List<T> subList(List<T> list, int start, int end) {
        if (list == null) {
            return null;
        }
        if (start < 0) {
            start = 0;
        }
        if (end > list.size()) {
            end = list.size();
        }
        if (start > end) {
            return List.of();
        }
        return list.subList(start, end);
    }

}
