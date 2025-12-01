package com.szu.alumni.component.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 帖子操作类型枚举
 * 用于 Kafka 消息中标识操作类型
 * 
 * @author SmartAlumniRecord
 */
@Getter
@RequiredArgsConstructor
public enum PostActionEnum {
    
    /**
     * 点赞操作
     */
    LIKE("LIKE", "点赞"),
    
    /**
     * 取消点赞操作
     */
    UNLIKE("UNLIKE", "取消点赞");

    /**
     * 操作编码（存储到数据库和Kafka消息中）
     */
    @EnumValue
    @JsonValue
    private final String code;

    /**
     * 操作描述
     */
    private final String description;

    /**
     * 根据编码获取枚举
     *
     * @param code 操作编码
     * @return 对应的枚举值，如果不存在则返回 null
     */
    public static PostActionEnum fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (PostActionEnum action : values()) {
            if (action.getCode().equals(code)) {
                return action;
            }
        }
        return null;
    }

    /**
     * 判断是否为点赞操作
     *
     * @param action 操作类型
     * @return true-是点赞操作，false-不是
     */
    public static boolean isLike(PostActionEnum action) {
        return LIKE == action;
    }

    /**
     * 判断是否为取消点赞操作
     *
     * @param action 操作类型
     * @return true-是取消点赞操作，false-不是
     */
    public static boolean isUnlike(PostActionEnum action) {
        return UNLIKE == action;
    }
}

