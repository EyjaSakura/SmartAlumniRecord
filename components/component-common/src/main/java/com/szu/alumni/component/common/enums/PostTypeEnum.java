package com.szu.alumni.component.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 帖子类型枚举
 * 
 * @author SmartAlumniRecord
 */
@Getter
@AllArgsConstructor
public enum PostTypeEnum implements IEnum<Integer> {

    /**
     * 普通动态
     */
    NORMAL(1, "普通动态"),

    /**
     * 班级动态
     */
    CLASS(2, "班级动态"),

    /**
     * 通知公告
     */
    NOTICE(3, "通知公告");

    /**
     * 类型值（存储到数据库时使用）
     */
    @EnumValue
    @JsonValue
    private final Integer value;

    /**
     * 类型描述
     */
    private final String description;

    /**
     * 根据值获取枚举
     * 
     * @param value 类型值
     * @return 对应的枚举，如果不存在则返回null
     */
    @JsonCreator
    public static PostTypeEnum fromValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (PostTypeEnum type : PostTypeEnum.values()) {
            if (type.getValue().equals(value)) {
                return type;
            }
        }
        return null;
    }

    /**
     * 判断是否为有效的类型值
     * 
     * @param value 类型值
     * @return 是否有效
     */
    public static boolean isValid(Integer value) {
        return fromValue(value) != null;
    }
}

