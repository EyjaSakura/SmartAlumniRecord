package com.szu.alumni.component.common.constant;

import lombok.Getter;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/11 12:15
 */
@Getter
public enum UserAuthStatus {

    UNVERIFIED("UNVERIFIED", "未认证"),
    PENDING("PENDING", "待审核"),
    VERIFIED("VERIFIED", "已认证");

    private final String code;
    private final String message;

    UserAuthStatus(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
