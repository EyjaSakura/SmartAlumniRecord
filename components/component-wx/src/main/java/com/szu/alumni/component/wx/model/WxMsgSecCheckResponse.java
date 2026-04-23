package com.szu.alumni.component.wx.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 文本内容安全检测响应体（2.0 版本）
 *
 * @author SmartAlumniRecord
 */
@Data
public class WxMsgSecCheckResponse {

    /**
     * 错误码，0 表示成功
     */
    @JsonProperty("errcode")
    private Integer errcode;

    /**
     * 错误信息
     */
    @JsonProperty("errmsg")
    private String errmsg;

    /**
     * 综合结果对象
     */
    @JsonProperty("result")
    private Result result;

    /**
     * 唯一请求标识
     */
    @JsonProperty("trace_id")
    private String traceId;

    /**
     * 详细检测结果数组
     */
    @JsonProperty("detail")
    private List<Detail> detail;

    /**
     * 综合结果内部类
     */
    @Data
    public static class Result {
        /**
         * 建议：risky=违规，pass=通过，review=审核
         */
        @JsonProperty("suggest")
        private String suggest;

        /**
         * 命中标签
         * 100: 正常
         * 20001: 时政
         * 20002: 色情
         * 20006: 违法犯罪
         * 21000: 其他
         */
        @JsonProperty("label")
        private Integer label;
    }

    /**
     * 详细检测结果内部类
     */
    @Data
    public static class Detail {
        /**
         * 策略类型
         */
        @JsonProperty("strategy")
        private String strategy;

        /**
         * 错误码
         */
        @JsonProperty("errcode")
        private Integer errcode;

        /**
         * 建议
         */
        @JsonProperty("suggest")
        private String suggest;

        /**
         * 标签
         */
        @JsonProperty("label")
        private Integer label;
    }
}
