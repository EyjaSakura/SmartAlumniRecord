package com.szu.alumni.component.common.enums;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/4/23 18:35
 */

import lombok.Getter;

/**
 *  微信内容安全识别进度枚举
 */
@Getter
public enum WechatCheckStatusEnum {

    /**
     * 处理中
     */
    PROCESSING(0),

    /**
     * 已完成
     */
    FINISHED(1),

    /**
     * 回调失败
     */
    FAILED(2);

    private final Integer code;

    WechatCheckStatusEnum(Integer code) {
        this.code = code;
    }
}
