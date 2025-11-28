package com.szu.alumni.component.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 内容块类型枚举
 * 用于定义帖子内容块的类型
 * 
 * @author SmartAlumniRecord
 */
@Getter
@AllArgsConstructor
public enum ContentBlockTypeEnum implements IEnum<String> {

    /**
     * 文本块
     */
    TEXT("text", "文本"),

    /**
     * 图片块
     */
    IMAGE("image", "图片"),

    /**
     * 视频块
     */
    VIDEO("video", "视频");

    /**
     * 类型值（存储到数据库和JSON序列化时使用）
     */
    @EnumValue
    @JsonValue
    private final String value;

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
    public static ContentBlockTypeEnum fromValue(String value) {
        for (ContentBlockTypeEnum type : ContentBlockTypeEnum.values()) {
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
    public static boolean isValid(String value) {
        return fromValue(value) != null;
    }
}

