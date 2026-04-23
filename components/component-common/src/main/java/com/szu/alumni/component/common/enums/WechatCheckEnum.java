package com.szu.alumni.component.common.enums;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/4/23 18:25
 */

import lombok.Getter;

/**
 * 微信媒体内容安全检测 业务类型
 */
@Getter
public enum WechatCheckEnum {

    /**
     * 头像
     */
    AVATAR("avatar"),

    /**
     * 评论图片
     */
    COMMENT_IMAGE("comment_image");

    private final String code;

    WechatCheckEnum(String code) {
        this.code = code;
    }


}
