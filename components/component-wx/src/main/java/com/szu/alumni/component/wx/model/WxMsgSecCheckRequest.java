package com.szu.alumni.component.wx.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 文本内容安全检测请求体（2.0 版本）
 * 文档：https://developers.weixin.qq.com/miniprogram/dev/server/API/sec-center/sec-check/api_msgSecCheck.html
 *
 * @author SmartAlumniRecord
 */
@Data
public class WxMsgSecCheckRequest {

    /**
     * 待检测的文本内容（最大 5000 字符）
     */
    @JsonProperty("content")
    private String content;

    /**
     * 接口版本号，2.0 版本固定值为 "2"
     */
    @JsonProperty("version")
    private String version = "2";

    /**
     * 场景枚举值
     * 1：资料（如用户昵称、签名、个人资料等）
     * 2：评论
     * 3：论坛
     * 4：社交日志
     */
    @JsonProperty("scene")
    private Integer scene;

    /**
     * 用户的 openid（用户需在近两小时访问过小程序）
     */
    @JsonProperty("openid")
    private String openid;
}
