package com.szu.alumni.component.common.dto.post.request;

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
 * 模板字段选项请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "模板字段选项请求")
public class TemplateFieldOptionRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "选项ID（编辑时必填）", example = "1")
    private Long id;

    @Schema(description = "选项分组", example = "marketType", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "选项分组不能为空")
    private String optionGroup;

    @Schema(description = "选项值", example = "SELL", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "选项值不能为空")
    private String optionValue;

    @Schema(description = "选项标签", example = "出售", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "选项标签不能为空")
    private String optionLabel;

    @Schema(description = "选项图标", example = "🏪")
    private String optionIcon;

    @Schema(description = "排序号", example = "1")
    @NotNull(message = "排序号不能为空")
    private Integer sortOrder;

    @Schema(description = "是否启用", example = "true")
    @Builder.Default
    private Boolean isEnabled = true;
}
