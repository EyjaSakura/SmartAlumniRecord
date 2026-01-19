package com.szu.alumni.component.common.dto.post.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 字段选项响应
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "字段选项响应")
public class FieldOptionResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "选项ID", example = "1")
    private Long id;

    @Schema(description = "选项值", example = "SELL")
    private String value;

    @Schema(description = "选项标签", example = "出售")
    private String label;

    @Schema(description = "选项图标", example = "🏪")
    private String icon;

    @Schema(description = "排序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "是否启用", example = "true")
    private Boolean isEnabled;
}
