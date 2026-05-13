package com.szu.alumni.component.common.dto.score.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/5/13 9:37
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ScoreRulePagesRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "当前页码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer current;

    @Schema(description = "每页大小", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    private Integer size;

    @Schema(description = "行为中文名称", example = "发帖奖励", requiredMode = Schema.RequiredMode.REQUIRED)
    private String actionName;

    @Schema(description = "0 无限制 1 每日一次 2 每日限次 3 终身仅一次", example = "0", allowableValues = {"0", "1", "2", "3"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer limitType;

    @Schema(description = "状态 1 启用 0 关闭", example = "1", allowableValues = {"0", "1"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer status;

}
