package com.szu.alumni.component.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 性别枚举
 * 
 * @author SmartAlumniRecord
 */
@Getter
@AllArgsConstructor
public enum GenderEnum {

    /**
     * 男
     */
    MALE(1, "男"),

    /**
     * 女
     */
    FEMALE(2, "女"),

    /**
     * 未知
     */
    UNKNOWN(0, "未知");

    /**
     * 性别码
     */
    private final Integer code;

    /**
     * 描述
     */
    private final String desc;
}

