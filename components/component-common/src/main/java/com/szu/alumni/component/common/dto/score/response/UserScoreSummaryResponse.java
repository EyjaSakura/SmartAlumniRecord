package com.szu.alumni.component.common.dto.score.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户个人积分汇总响应
 *
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserScoreSummaryResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID", example = "1001")
    private Long userId;

    @Schema(description = "当前可用积分", example = "120")
    private Integer availableScore;

    @Schema(description = "累计获得积分", example = "360")
    private Integer totalIncome;

    @Schema(description = "累计消耗积分", example = "240")
    private Integer totalExpend;
}

