package com.szu.alumni.component.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 帖子状态机事件枚举
 * 定义帖子在状态流转过程中触发的事件
 * 
 * @author SmartAlumniRecord
 */
@Getter
@AllArgsConstructor
public enum PostEventEnum {

    /**
     * 提交审核事件
     */
    SUBMIT("SUBMIT", "提交审核"),

    /**
     * 审核通过事件
     */
    APPROVE("APPROVE", "审核通过"),

    /**
     * 审核屏蔽事件
     */
    BLOCK("BLOCK", "审核屏蔽"),

    /**
     * 待人工复核事件
     */
    MANUAL_REVIEW("MANUAL_REVIEW", "待人工复核"),

    /**
     * 人工审核通过事件
     */
    MANUAL_APPROVE("MANUAL_APPROVE", "人工审核通过"),

    /**
     * 人工审核屏蔽事件
     */
    MANUAL_BLOCK("MANUAL_BLOCK", "人工审核屏蔽"),

    /**
     * 删除事件
     */
    DELETE("DELETE", "删除"),

    /**
     * 修改事件
     */
    MODIFY("MODIFY", "修改");

    /**
     * 事件代码
     */
    private final String code;

    /**
     * 事件描述
     */
    private final String description;
}

