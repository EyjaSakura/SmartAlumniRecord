package com.szu.alumni.component.wx.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

/**
 * 微信内容安全检测结果
 *
 * @author SmartAlumniRecord
 */
@Data
public class WxMediaCheckResult {

    /**
     * 综合结果建议
     * pass：正常
     * risky：违规
     * review：疑似违规，需要人工审核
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
     * 详细检测结果数组
     */
    @JsonProperty("detail")
    private List<WxMediaCheckDetail> detail;
}
