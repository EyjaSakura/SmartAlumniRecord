package com.szu.alumni.component.wx.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 多媒体内容安全检测请求体（2.0 版本）
 * 文档：https://developers.weixin.qq.com/miniprogram/dev/server/API/sec-center/sec-check/api_mediacheckasync.html
 *
 * @author SmartAlumniRecord
 */
@Data
public class WxMediaCheckAsyncRequest {

    /**
     * 媒体文件的 URL
     * 支持图片格式：jpg, jpeg, png, bmp, gif（取首帧）
     * 支持音频格式：mp3, aac, ac3, wma, flac, vorbis, opus, wav
     */
    @JsonProperty("media_url")
    private String mediaUrl;

    /**
     * 媒体类型
     * 1：音频
     * 2：图片
     */
    @JsonProperty("media_type")
    private Integer mediaType;

    /**
     * 接口版本号，2.0 版本固定值为 2
     */
    @JsonProperty("version")
    private Integer version = 2;

    /**
     * 场景枚举值
     * 1：资料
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
