package com.szu.alumni.component.common.constant;

import lombok.Getter;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 21:42
 */
@Getter
public enum AlumniStatus {
    // 未认证
    NOT_VERIFIED(0),
    // 已认证
    VERIFIED(1);
    private final Integer code;

    AlumniStatus(Integer code) {
        this.code = code;
    }
}
