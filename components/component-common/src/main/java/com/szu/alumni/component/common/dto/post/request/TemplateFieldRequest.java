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
 * 模板字段请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "模板字段请求")
public class TemplateFieldRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "字段ID（编辑时必填）", example = "1")
    private Long id;

    @Schema(description = "模板编码", example = "MARKET", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模板编码不能为空")
    private String templateCode;

    @Schema(description = "字段编码", example = "price", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "字段编码不能为空")
    private String fieldCode;

    @Schema(description = "字段名称", example = "价格", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "字段名称不能为空")
    private String fieldName;

    @Schema(description = "字段类型", example = "NUMBER", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "字段类型不能为空")
    private String fieldType;

    @Schema(description = "是否必填", example = "false")
    @Builder.Default
    private Boolean isRequired = false;

    @Schema(description = "默认值", example = "0")
    private String defaultValue;

    @Schema(description = "占位提示文本", example = "请输入价格")
    private String placeholder;

    @Schema(description = "验证规则（JSON格式）", example = "{\"min\": 0, \"max\": 999999}")
    private String validationRule;

    @Schema(description = "排序号", example = "1")
    @NotNull(message = "排序号不能为空")
    private Integer sortOrder;

    @Schema(description = "是否启用", example = "true")
    @Builder.Default
    private Boolean isEnabled = true;
}
