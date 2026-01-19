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
 * 模板配置请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "模板配置请求")
public class TemplateConfigRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "模板ID（编辑时必填）", example = "1")
    private Long id;

    @Schema(description = "模板编码", example = "MARKET", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模板编码不能为空")
    private String templateCode;

    @Schema(description = "模板名称", example = "闲置集市", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "模板名称不能为空")
    private String templateName;

    @Schema(description = "模板图标", example = "🏪")
    private String templateIcon;

    @Schema(description = "模板描述", example = "二手交易、物品转让")
    private String templateDesc;

    @Schema(description = "排序号", example = "1")
    @NotNull(message = "排序号不能为空")
    private Integer sortOrder;

    @Schema(description = "是否启用", example = "true")
    @Builder.Default
    private Boolean isEnabled = true;
}
