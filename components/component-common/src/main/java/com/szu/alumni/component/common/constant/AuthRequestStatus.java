package com.szu.alumni.component.common.constant;

import lombok.Getter;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/11 12:16
 */
@Getter
public enum AuthRequestStatus {

    PENDING("PENDING","待审核"),
    APPROVED("APPROVED","已通过"),
    REJECTED("REJECTED","被拒绝");

    private final String code;
    private final String description;

    AuthRequestStatus(String code, String description) {
        this.code = code;
        this.description = description;
    }
}
