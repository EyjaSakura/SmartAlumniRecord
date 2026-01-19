package com.szu.alumni.component.common.dto.post.response;

import com.szu.alumni.component.common.entity.post.PostTemplateConfigEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 模板配置响应（包含字段信息）
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "模板配置响应")
public class TemplateConfigResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "模板ID", example = "1")
    private Long id;

    @Schema(description = "模板编码", example = "MARKET")
    private String templateCode;

    @Schema(description = "模板名称", example = "闲置集市")
    private String templateName;

    @Schema(description = "模板图标", example = "🏪")
    private String templateIcon;

    @Schema(description = "模板描述", example = "二手交易、物品转让")
    private String templateDesc;

    @Schema(description = "排序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "是否启用", example = "true")
    private Boolean isEnabled;

    @Schema(description = "字段列表")
    private List<TemplateFieldResponse> fields;

    /**
     * 从实体转换（不包含字段列表）
     * 
     * @param entity 模板配置实体
     * @return 模板配置响应
     */
    public static TemplateConfigResponse from(PostTemplateConfigEntity entity) {
        return TemplateConfigResponse.builder()
                .id(entity.getId())
                .templateCode(entity.getTemplateCode())
                .templateName(entity.getTemplateName())
                .templateIcon(entity.getTemplateIcon())
                .templateDesc(entity.getTemplateDesc())
                .sortOrder(entity.getSortOrder())
                .isEnabled(entity.getIsEnabled())
                .build();
    }

    /**
     * 从实体转换（包含字段列表）
     * 
     * @param entity 模板配置实体
     * @param fields 字段列表
     * @return 模板配置响应
     */
    public static TemplateConfigResponse from(PostTemplateConfigEntity entity, List<TemplateFieldResponse> fields) {
        return TemplateConfigResponse.builder()
                .id(entity.getId())
                .templateCode(entity.getTemplateCode())
                .templateName(entity.getTemplateName())
                .templateIcon(entity.getTemplateIcon())
                .templateDesc(entity.getTemplateDesc())
                .sortOrder(entity.getSortOrder())
                .isEnabled(entity.getIsEnabled())
                .fields(fields)
                .build();
    }
}
