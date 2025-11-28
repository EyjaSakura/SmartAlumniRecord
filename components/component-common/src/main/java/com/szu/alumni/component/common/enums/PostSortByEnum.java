package com.szu.alumni.component.common.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.IEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 帖子排序方式枚举
 * 用于定义帖子列表的排序规则
 * 
 * @author SmartAlumniRecord
 */
@Getter
@AllArgsConstructor
public enum PostSortByEnum implements IEnum<String> {

    /**
     * 按时间排序（置顶帖子优先）
     */
    TIME("time", "时间"),

    /**
     * 按热度排序（综合点赞数、评论数、分享数）
     */
    HOT("hot", "热度"),

    /**
     * 按关注排序（关注用户的帖子优先）
     */
    FOLLOW("follow", "关注");

    /**
     * 排序值（用于API参数和JSON序列化）
     */
    @EnumValue
    @JsonValue
    private final String value;

    /**
     * 排序描述
     */
    private final String description;

    /**
     * 根据值获取枚举
     * 
     * @param value 排序值
     * @return 对应的枚举，如果不存在则返回null
     */
    @JsonCreator
    public static PostSortByEnum fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (PostSortByEnum sortBy : PostSortByEnum.values()) {
            if (sortBy.getValue().equals(value)) {
                return sortBy;
            }
        }
        return null;
    }

    /**
     * 判断是否为有效的排序值
     * 
     * @param value 排序值
     * @return 是否有效
     */
    public static boolean isValid(String value) {
        return fromValue(value) != null;
    }
}

