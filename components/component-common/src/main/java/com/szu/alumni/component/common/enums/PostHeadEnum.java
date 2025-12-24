package com.szu.alumni.component.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 帖子热度枚举（作为冷/热帖的核心标识）
 * 用于策略选择、业务逻辑判断、数据持久化等场景
 */
@Getter
@AllArgsConstructor
public enum PostHeadEnum {

    /**
     * 冷帖：低流量、低互动（点赞/评论/收藏少）的帖子
     */
    COLD_POST("COLD", "冷帖", 0),

    /**
     * 热帖：高流量、高互动的帖子（如首页推荐、置顶帖）
     */
    HOT_POST("HOT", "热帖", 1),


    /**
     * （可选扩展）超热帖：爆款帖子（百万级互动）
     */
    SUPER_HOT_POST("SUPER_HOT", "超热帖", 2);

    /**
     * 热度标识（用于数据库存储、接口传输）
     */
    private final String code;

    /**
     * 热度描述（用于日志、前端展示）
     */
    private final String desc;

    /**
     * 热度权重（用于排序、优先级判断）
     */
    private final Integer weight;

    public static PostHeadEnum getByCondition(boolean condition) {
        return condition ? HOT_POST : COLD_POST;
    }
}
