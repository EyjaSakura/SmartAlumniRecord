package com.szu.alumni.component.common.dto.score.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 积分规则分页响应
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScoreRulePageResponse implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键 ID", example = "1")
    private Long id;

    @Schema(description = "行为唯一标识", example = "post")
    private String actionCode;

    @Schema(description = "行为中文名称", example = "发帖")
    private String actionName;

    @Schema(description = "单次变动积分", example = "10")
    private Integer score;

    @Schema(description = "限制类型：0 无限制 1 每日一次 2 每日限次 3 终身仅一次", example = "0")
    private Integer limitType;

    @Schema(description = "每日限次时有效，最大可参与次数", example = "5")
    private Integer dailyMaxTimes;

    @Schema(description = "状态 1 启用 0 关闭", example = "1")
    private Integer status;

    @Schema(description = "排序序号", example = "1")
    private Integer sort;

    @Schema(description = "备注", example = "发帖奖励积分")
    private String remark;

    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2024-01-01 12:00:00")
    private LocalDateTime updateTime;
}
