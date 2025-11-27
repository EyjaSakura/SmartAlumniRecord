package com.szu.alumni.component.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 帖子状态枚举
 * 
 * @author SmartAlumniRecord
 */
@Getter
@AllArgsConstructor
public enum PostStatusEnum {

    /**
     * 已删除
     */
    DELETED(0, "已删除"),

    /**
     * 正常
     */
    NORMAL(1, "正常"),

    /**
     * 已屏蔽
     */
    BLOCKED(2, "已屏蔽");

    /**
     * 状态值（存储到数据库时使用）
     */
    @EnumValue
    @JsonValue
    private final Integer value;

    /**
     * 状态描述
     */
    private final String description;

    /**
     * 根据值获取枚举
     * 
     * @param value 状态值
     * @return 对应的枚举，如果不存在则返回null
     */
    public static PostStatusEnum fromValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (PostStatusEnum status : PostStatusEnum.values()) {
            if (status.getValue().equals(value)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 判断是否为正常状态
     * 
     * @param value 状态值
     * @return 是否正常
     */
    public static boolean isNormal(Integer value) {
        return NORMAL.getValue().equals(value);
    }

    /**
     * 判断是否为删除状态
     * 
     * @param value 状态值
     * @return 是否删除
     */
    public static boolean isDeleted(Integer value) {
        return DELETED.getValue().equals(value);
    }
}

