package com.szu.alumni.component.common.dto.post.response;

import com.szu.alumni.component.common.entity.post.PostTemplateFieldEntity;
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
 * 模板字段响应
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "模板字段响应")
public class TemplateFieldResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "字段ID", example = "1")
    private Long id;

    @Schema(description = "字段编码", example = "price")
    private String fieldCode;

    @Schema(description = "字段名称", example = "价格")
    private String fieldName;

    @Schema(description = "字段类型", example = "NUMBER")
    private FieldTypeEnum fieldType;

    @Schema(description = "是否必填", example = "true")
    private Boolean isRequired;

    @Schema(description = "默认值", example = "0")
    private String defaultValue;

    @Schema(description = "占位提示文本", example = "请输入价格")
    private String placeholder;

    @Schema(description = "排序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "是否启用", example = "true")
    private Boolean isEnabled;

    @Schema(description = "选项列表（用于下拉框、单选框）")
    private List<FieldOptionResponse> options;

    /**
     * 从实体转换（不包含选项）
     * 
     * @param entity 模板字段实体
     * @return 模板字段响应
     */
    public static TemplateFieldResponse from(PostTemplateFieldEntity entity) {
        return TemplateFieldResponse.builder()
                .id(entity.getId())
                .fieldCode(entity.getFieldCode())
                .fieldName(entity.getFieldName())
                .fieldType(entity.getFieldType())
                .isRequired(entity.getIsRequired())
                .defaultValue(entity.getDefaultValue())
                .placeholder(entity.getPlaceholder())
                .sortOrder(entity.getSortOrder())
                .isEnabled(entity.getIsEnabled())
                .build();
    }

    /**
     * 从实体转换（包含选项）
     * 
     * @param entity 模板字段实体
     * @param options 选项列表
     * @return 模板字段响应
     */
    public static TemplateFieldResponse from(PostTemplateFieldEntity entity, List<FieldOptionResponse> options) {
        return TemplateFieldResponse.builder()
                .id(entity.getId())
                .fieldCode(entity.getFieldCode())
                .fieldName(entity.getFieldName())
                .fieldType(entity.getFieldType())
                .isRequired(entity.getIsRequired())
                .defaultValue(entity.getDefaultValue())
                .placeholder(entity.getPlaceholder())
                .sortOrder(entity.getSortOrder())
                .isEnabled(entity.getIsEnabled())
                .options(options)
                .build();
    }
}
