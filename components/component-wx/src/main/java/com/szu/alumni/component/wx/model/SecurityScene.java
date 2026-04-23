package com.szu.alumni.component.wx.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 内容安全检测场景枚举
 *
 * @author SmartAlumniRecord
 */
@Getter
public enum SecurityScene {

    /**
     * 资料场景（用户昵称、签名、个人资料等）
     */
    PROFILE(1, "资料"),

    /**
     * 评论场景
     */
    COMMENT(2, "评论"),

    /**
     * 论坛场景（帖子、动态等）
     */
    FORUM(3, "论坛"),

    /**
     * 社交日志场景
     */
    SOCIAL(4, "社交日志");

    /**
     * 微信场景值
     */
    private final Integer code;

    /**
     * 场景描述
     */
    private final String description;

    /**
     * 枚举构造函数
     *
     * @param code 场景代码
     * @param description 场景描述
     */
    SecurityScene(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    /**
     * 根据 code 获取场景
     */
    @JsonCreator
    public static SecurityScene fromCode(Integer code) {
        for (SecurityScene scene : values()) {
            if (scene.code.equals(code)) {
                return scene;
            }
        }
        return FORUM;
    }


}
