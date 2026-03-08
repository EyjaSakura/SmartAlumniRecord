package com.szu.alumni.component.common.dto.post.common;

import com.szu.alumni.component.common.dto.post.response.FieldOptionResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 字段选项简化响应（用于发帖时返回给前端）
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "字段选项简化响应")
public class FieldOptionInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "选项值", example = "SELL")
    private String value;

    @Schema(description = "选项标签", example = "出售")
    private String label;

    /**
     * 从完整的FieldOptionResponse转换
     * 
     * @param option 完整的字段选项响应
     * @return 简化的字段选项响应
     */
    public static FieldOptionInfo from(FieldOptionResponse option) {
        return FieldOptionInfo.builder()
                .value(option.getValue())
                .label(option.getLabel())
                .build();
    }
}
