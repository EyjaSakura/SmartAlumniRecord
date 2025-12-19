package com.szu.alumni.component.common.dto.tencent.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文本内容安全检测响应
 * 
 * @author SZU Alumni Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "文本内容安全检测响应")
public class TextModerationResponse {
    
    @Schema(description = "策略编号")
    @JsonProperty("BizType")
    private String bizType;
    
    @Schema(description = "处置建议：Block-建议直接违规处置，Review-建议人工二次确认，Pass-未识别到风险")
    @JsonProperty("Suggestion")
    private String suggestion;
    
    @Schema(description = "恶意标签：Normal-正常，Porn-色情，Abuse-谩骂，Ad-广告等")
    @JsonProperty("Label")
    private String label;
    
    @Schema(description = "二级子标签，表示Label下更细分的违规点")
    @JsonProperty("SubLabel")
    private String subLabel;
    
    @Schema(description = "SubLabel的置信度，取值范围0-100，值越高代表置信度越高")
    @JsonProperty("Score")
    private Integer score;
    
    @Schema(description = "命中的关键词列表")
    @JsonProperty("Keywords")
    private List<String> keywords;
    
    @Schema(description = "检测详细信息")
    @JsonProperty("DetailResults")
    private List<DetailResult> detailResults;
    
    @Schema(description = "风险详情")
    @JsonProperty("RiskDetails")
    private List<RiskDetail> riskDetails;
    
    @Schema(description = "附加信息")
    @JsonProperty("Extra")
    private String extra;
    
    @Schema(description = "数据ID")
    @JsonProperty("DataId")
    private String dataId;
    
    @Schema(description = "历史上下文关联字段（不推荐使用）")
    @JsonProperty("ContextText")
    private String contextText;
    
    @Schema(description = "情感分析（不推荐使用）")
    @JsonProperty("SentimentAnalysis")
    private Object sentimentAnalysis;
    
    @Schema(description = "命中类型（不推荐使用）")
    @JsonProperty("HitType")
    private String hitType;
    
    @Schema(description = "会话ID")
    @JsonProperty("SessionId")
    private String sessionId;
    
    @Schema(description = "请求唯一ID")
    @JsonProperty("RequestId")
    private String requestId;
    
    /**
     * 判断是否通过检测
     * @return true-通过，false-未通过
     */
    public boolean isPass() {
        return "Pass".equals(suggestion);
    }
    
    /**
     * 判断是否需要人工审核
     * @return true-需要，false-不需要
     */
    public boolean isReview() {
        return "Review".equals(suggestion);
    }
    
    /**
     * 判断是否建议拦截
     * @return true-拦截，false-不拦截
     */
    public boolean isBlock() {
        return "Block".equals(suggestion);
    }
    
    /**
     * 详细检测结果
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "详细检测结果")
    public static class DetailResult {
        
        @Schema(description = "标签：Polity-涉政，Ad-广告，Abuse-谩骂，Illegal-违法，Porn-色情等")
        @JsonProperty("Label")
        private String label;
        
        @Schema(description = "二级标签")
        @JsonProperty("SubLabel")
        private String subLabel;
        
        @Schema(description = "处置建议：Block/Review/Pass")
        @JsonProperty("Suggestion")
        private String suggestion;
        
        @Schema(description = "命中关键词")
        @JsonProperty("Keywords")
        private List<String> keywords;
        
        @Schema(description = "置信度，0-100")
        @JsonProperty("Score")
        private Integer score;
        
        @Schema(description = "库类型")
        @JsonProperty("LibType")
        private Integer libType;
        
        @Schema(description = "库ID")
        @JsonProperty("LibId")
        private String libId;
        
        @Schema(description = "库名称")
        @JsonProperty("LibName")
        private String libName;
        
        @Schema(description = "标签")
        @JsonProperty("Tags")
        private List<String> tags;
        
        @Schema(description = "命中信息")
        @JsonProperty("HitInfos")
        private List<HitInfo> hitInfos;
    }
    
    /**
     * 命中信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "命中信息")
    public static class HitInfo {
        
        @Schema(description = "类型：Keyword-关键词")
        @JsonProperty("Type")
        private String type;
        
        @Schema(description = "关键词")
        @JsonProperty("Keyword")
        private String keyword;
        
        @Schema(description = "库名称")
        @JsonProperty("LibName")
        private String libName;
        
        @Schema(description = "位置信息")
        @JsonProperty("Positions")
        private List<Position> positions;
    }
    
    /**
     * 位置信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "位置信息")
    public static class Position {
        
        @Schema(description = "起始位置")
        @JsonProperty("Start")
        private Integer start;
        
        @Schema(description = "结束位置")
        @JsonProperty("End")
        private Integer end;
    }
    
    /**
     * 风险详情
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "风险详情")
    public static class RiskDetail {
        
        @Schema(description = "风险类型")
        @JsonProperty("RiskType")
        private String riskType;
        
        @Schema(description = "风险等级")
        @JsonProperty("RiskLevel")
        private String riskLevel;
    }
}

