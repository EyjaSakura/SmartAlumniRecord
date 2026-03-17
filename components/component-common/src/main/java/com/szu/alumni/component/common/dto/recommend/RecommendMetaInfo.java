package com.szu.alumni.component.common.dto.recommend;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

/**
 * 推荐元信息
 * 用于调试和分析推荐结果
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "推荐元信息")
public class RecommendMetaInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "总召回数量", example = "1000")
    private Integer totalRecallCount;

    @Schema(description = "精排后数量", example = "200")
    private Integer rankedCount;

    @Schema(description = "最终返回数量", example = "20")
    private Integer finalCount;

    @Schema(description = "各路召回统计", example = "{\"VECTOR\": 400, \"FRIEND\": 250, \"HOT\": 200}")
    private Map<String, Integer> recallTypeStats;

    @Schema(description = "召回耗时(ms)", example = "120")
    private Long recallCostTime;

    @Schema(description = "精排耗时(ms)", example = "80")
    private Long rankCostTime;

    @Schema(description = "总耗时(ms)", example = "200")
    private Long totalCostTime;

    @Schema(description = "是否命中缓存", example = "false")
    private Boolean cacheHit;

    @Schema(description = "推荐策略版本", example = "v1.0")
    @Builder.Default
    private String strategyVersion = "v1.0";
}
