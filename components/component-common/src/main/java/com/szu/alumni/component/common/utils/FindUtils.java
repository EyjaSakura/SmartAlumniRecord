package com.szu.alumni.component.common.utils;

/**
 * 查找工具类
 */
public final class FindUtils {
    FindUtils() {}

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
}
