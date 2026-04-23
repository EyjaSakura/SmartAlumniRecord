package com.szu.alumni.component.common.enums;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/4/23 18:28
 */

import lombok.Getter;

/**
 * 头像审核状态
 */
@Getter
public enum AvatarAuditStatus {
    /**
     * 审核中
     */
    PENDING(0),

    /**
     * 通过
     */
    PASS(1),

    /**
     * 违规
     */
    RISKY(2);

    private final Integer value;

    AvatarAuditStatus(Integer value) {
        this.value = value;
    }
}
