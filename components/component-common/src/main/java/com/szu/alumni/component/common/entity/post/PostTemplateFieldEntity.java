package com.szu.alumni.component.common.entity.post;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.dto.post.request.TemplateFieldRequest;
import com.szu.alumni.component.common.entity.BaseEntity;
import com.szu.alumni.component.common.enums.FieldTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;

/**
 * 帖子模板字段实体
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("tb_post_template_field")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "帖子模板字段实体")
public class PostTemplateFieldEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "模板编码", example = "MARKET")
    private String templateCode;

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

    /**
     * 从请求转换为实体
     * 
     * @param request 模板字段请求
     * @return 模板字段实体
     */
    public static PostTemplateFieldEntity from(TemplateFieldRequest request) {
        return PostTemplateFieldEntity.builder()
                .templateCode(request.getTemplateCode())
                .fieldCode(request.getFieldCode())
                .fieldName(request.getFieldName())
                .fieldType(request.getFieldType())
                .isRequired(request.getIsRequired())
                .defaultValue(request.getDefaultValue())
                .placeholder(request.getPlaceholder())
                .sortOrder(request.getSortOrder())
                .isEnabled(request.getIsEnabled())
                .build();
    }
}
