package com.szu.alumni.component.common.dto.score.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 更新积分规则请求 DTO
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateScoreRuleRequest implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键 ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "ID 不能为空")
    private Long id;

    @Schema(description = "行为唯一标识：例如 post 发帖/share 转发/comment 评论/register 注册", example = "post", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "行为标识不能为空")
    private String actionCode;

    @Schema(description = "行为中文名称", example = "发帖", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "行为名称不能为空")
    private String actionName;

    @Schema(description = "单次变动积分（正数表示加分，负数表示减分，不能为0）", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "积分不能为空")
    private Integer score;

    @Schema(description = "0 无限制 1 每日一次 2 每日限次 3 终身仅一次", example = "0", allowableValues = {"0", "1", "2", "3"}, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "限制类型不能为空")
    private Integer limitType;

    @Schema(description = "每日限次时有效，最大可参与次数，0=不限制", example = "5", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "每日限次不能为空")
    private Integer dailyMaxTimes;

    @Schema(description = "状态 1 启用 0 关闭", example = "1", allowableValues = {"0", "1"}, requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "状态不能为空")
    private Integer status;

    @Schema(description = "排序序号", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序序号不能为空")
    private Integer sort;

    @Schema(description = "备注", example = "发帖奖励积分")
    private String remark;
}
