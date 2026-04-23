package com.szu.alumni.component.wx.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 多媒体内容安全检测响应体（2.0 版本）
 * 文档：https://developers.weixin.qq.com/miniprogram/dev/server/API/sec-center/sec-check/api_mediacheckasync.html
 *
 * @author SmartAlumniRecord
 */
@Data
public class WxMediaCheckAsyncResponse {

    /**
     * 错误码，0 表示成功
     * -1008 表示下载媒体文件失败
     */
    @JsonProperty("errcode")
    private Integer errcode;

    /**
     * 错误信息
     */
    @JsonProperty("errmsg")
    private String errmsg;

    /**
     * 唯一请求标识，用于匹配异步推送结果
     */
    @JsonProperty("trace_id")
    private String traceId;
}
