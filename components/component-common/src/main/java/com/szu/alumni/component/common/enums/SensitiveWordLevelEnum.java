package com.szu.alumni.component.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 敏感词等级枚举
 * 定义敏感词的严重程度级别
 * 
 * @author SmartAlumniRecord
 */
@Getter
@AllArgsConstructor
public enum SensitiveWordLevelEnum implements IEnum<String> {

    /**
     * 无敏感词
     */
    NONE("无", "没有敏感词，直接发布成功！"),

    /**
     * 低级别敏感词
     * 处理方式：可能需要人工审核
     */
    LOW("低", "低等级敏感词，需要人工审核"),

    /**
     * 中级别敏感词
     * 处理方式：建议进入人工审核
     */
    MEDIUM("中", "中等级敏感词，需要人工审核"),

    /**
     * 高级别敏感词
     * 处理方式：直接拒绝发布
     */
    HIGH( "高", "高等级敏感词，发布失败！");

    /**
     * 等级值（存储到数据库时使用）
     */
    @EnumValue
    @JsonValue
    private final String value;

    /**
     * 等级描述（中文）
     */
    private final String description;

    /**
     * 根据值获取枚举
     * 
     * @param value 等级值
     * @return 对应的枚举，如果不存在则返回null
     */
    @JsonProperty
    public static SensitiveWordLevelEnum fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (SensitiveWordLevelEnum level : SensitiveWordLevelEnum.values()) {
            if (level.getValue().equals(value)) {
                return level;
            }
        }
        return null;
    }

    /**
     * 判断是否为高级别敏感词
     * 
     * @param level 敏感词等级
     * @return 是否为高级别
     */
    public static boolean isHigh(SensitiveWordLevelEnum level) {
        return HIGH == level;
    }

    /**
     * 判断是否需要拒绝发布（高级别）
     * 
     * @param level 敏感词等级
     * @return 是否需要拒绝发布
     */
    public static boolean shouldReject(SensitiveWordLevelEnum level) {
        return HIGH == level;
    }

    /**
     * 判断是否需要人工审核（中、低级别）
     * 
     * @param level 敏感词等级
     * @return 是否需要人工审核
     */
    public static boolean needsReview(SensitiveWordLevelEnum level) {
        return level == LOW || level == MEDIUM;
    }

    /**
     * 判断是否包含敏感词（非无级别）
     * 
     * @param level 敏感词等级
     * @return 是否包含敏感词
     */
    public static boolean hasSensitiveWords(SensitiveWordLevelEnum level) {
        return level != null && level != NONE;
    }
}

