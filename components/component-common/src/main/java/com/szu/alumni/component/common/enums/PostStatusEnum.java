package com.szu.alumni.component.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * 帖子状态枚举
 * 
 * @author SmartAlumniRecord
 */
@Getter
@AllArgsConstructor
public enum PostStatusEnum implements IEnum<String> {

    /**
     * 已删除
     */
    DELETED("DELETED", "已删除"),

    /**
     * 正常
     */
    NORMAL("NORMAL", "正常"),

    /**
     * 已屏蔽
     */
    BLOCKED("BLOCKED", "已屏蔽"),

    /**
     * 审核中
     */
    REVIEWING("REVIEWING", "审核中");

    /**
     * 状态值（存储到数据库时使用）
     */
    @EnumValue
    @JsonValue
    private final String value;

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
    @JsonProperty
    public static PostStatusEnum fromValue(String value) {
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
     * @param postStatusEnum 状态
     * @return 是否正常
     */
    public static boolean isNormal(PostStatusEnum postStatusEnum) {
        return NORMAL == postStatusEnum;
    }

    /**
     * 获取全部状态
     */
    public static List<PostStatusEnum> getAllStatus() {
        return List.of(values());
    }
}

