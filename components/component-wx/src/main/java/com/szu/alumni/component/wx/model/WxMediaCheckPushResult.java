package com.szu.alumni.component.wx.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 微信内容安全异步检测结果推送
 * 文档：https://developers.weixin.qq.com/miniprogram/dev/server/API/sec-center/sec-check/api_mediacheckasync.html
 *
 * @author SmartAlumniRecord
 */
@Data
public class WxMediaCheckPushResult {

    /**
     * 小程序的 username
     */
    @JsonProperty("ToUserName")
    private String toUserName;

    /**
     * 平台推送服务 UserName
     */
    @JsonProperty("FromUserName")
    private String fromUserName;

    /**
     * 发送时间（时间戳）
     */
    @JsonProperty("CreateTime")
    private Long createTime;

    /**
     * 消息类型，默认为：event
     */
    @JsonProperty("MsgType")
    private String msgType;

    /**
     * 事件类型，默认为：wxa_media_check
     */
    @JsonProperty("Event")
    private String event;

    /**
     * 小程序的 appid
     */
    @JsonProperty("appid")
    private String appid;

    /**
     * 任务 id，用于匹配单次请求
     */
    @JsonProperty("trace_id")
    private String traceId;

    /**
     * 接口版本号，可用于区分接口版本
     */
    @JsonProperty("version")
    private Integer version;

    /**
     * 错误码，仅当该值为 0 时，结果有效
     * -1008 表示下载媒体文件失败
     */
    @JsonProperty("errcode")
    private Integer errcode;

    /**
     * 检测结果（综合结果）
     */
    @JsonProperty("result")
    private WxMediaCheckResult result;

    /**
     * 检测结果（详细结果）
     */
    @JsonProperty("detail")
    private List<WxMediaCheckDetail> detail;

}
