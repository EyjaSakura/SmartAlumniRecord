package com.szu.alumni.component.wx.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 微信内容安全检测详细结果项
 *
 * @author SmartAlumniRecord
 */
@Data
public class WxMediaCheckDetail {

    /**
     * 策略类型
     */
    @JsonProperty("strategy")
    private String strategy;

    /**
     * 错误码，仅当该值为 0 时，该项结果有效
     */
    @JsonProperty("errcode")
    private Integer errcode;

    /**
     * 检测建议
     * pass：正常
     * risky：违规
     * review：疑似违规
     */
    @JsonProperty("suggest")
    private String suggest;

    /**
     * 命中标签枚举值
     * 100：正常
     * 20001：时政
     * 20002：色情
     * 20006：违法犯罪
     * 21000：其他
     */
    @JsonProperty("label")
    private Integer label;

    /**
     * 置信度，0-100
     * 越高代表代表越有可能属于当前返回的标签
     */
    @JsonProperty("prob")
    private Integer prob;
}
