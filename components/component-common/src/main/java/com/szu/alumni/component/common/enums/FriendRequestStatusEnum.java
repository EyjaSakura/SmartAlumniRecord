package com.szu.alumni.component.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 14:33
 */
@Getter
@AllArgsConstructor
public enum FriendRequestStatusEnum {

    PENDING("PENDING", "待处理"),

    ACCEPTED("ACCEPTED", "已接受"),

    REJECTED("REJECTED", "已拒绝"),

    EXPIRED("EXPIRED", "已过期");

    /**
     * 状态码
     */
    private final String code;

    /**
     * 描述
     */
    private final String desc;

    public static FriendRequestStatusEnum fromCode(String code) {
        for (FriendRequestStatusEnum value : FriendRequestStatusEnum.values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }
}
