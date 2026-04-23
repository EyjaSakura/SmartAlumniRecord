package com.szu.alumni.component.wx.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 媒体类型枚举
 *
 * @author SmartAlumniRecord
 */
@Getter
public enum MediaType {

    /**
     * 音频
     */
    AUDIO(1, "音频"),

    /**
     * 图片
     */
    IMAGE(2, "图片");

    /**
     * 微信媒体类型值
     */
    private final Integer code;

    /**
     * 类型描述
     */
    private final String description;

    /**
     * 枚举构造函数
     *
     * @param code 媒体类型代码
     * @param description 类型描述
     */
    MediaType(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据 code 获取媒体类型
     */
    @JsonCreator
    public static MediaType fromCode(Integer code) {
        for (MediaType type : MediaType.values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        return null;
    }



}
