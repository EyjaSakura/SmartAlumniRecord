package com.szu.alumni.component.common.dto.post.common;

import com.szu.alumni.component.common.dto.post.response.FieldOptionResponse;
import com.szu.alumni.component.common.dto.post.response.TemplateFieldResponse;
import com.szu.alumni.component.common.enums.FieldTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 模板字段简化响应（用于发帖时返回给前端）
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "模板字段简化响应")
public class TemplateFieldInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "字段编码", example = "price")
    private String fieldCode;

    @Schema(description = "字段名称", example = "价格")
    private String fieldName;

    @Schema(description = "字段类型", example = "TEXT")
    private FieldTypeEnum fieldType;

    @Schema(description = "是否必填", example = "true")
    private Boolean isRequired;

    @Schema(description = "排序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "占位提示文本", example = "请输入价格")
    private String placeholder;

    @Schema(description = "选项列表（用于下拉框、单选框）")
    private List<FieldOptionInfo> options;

    @Schema(description = "输入值（用户填写的值）")
    private String value;

    /**
     * 从完整的TemplateFieldResponse转换
     * 
     * @param field 完整的模板字段响应
     * @return 简化的模板字段响应
     */
    public static TemplateFieldInfo from(TemplateFieldResponse field) {
        List<FieldOptionInfo> options = null;
        if (field.getOptions() != null) {
            options = field.getOptions().stream()
                    .filter(FieldOptionResponse::getIsEnabled)
                    .map(FieldOptionInfo::from)
                    .toList();
        }

        return TemplateFieldInfo.builder()
                .fieldCode(field.getFieldCode())
                .fieldName(field.getFieldName())
                .fieldType(field.getFieldType())
                .isRequired(field.getIsRequired())
                .sortOrder(field.getSortOrder())
                .placeholder(field.getPlaceholder())
                .options(options)
                .build();
    }
}
