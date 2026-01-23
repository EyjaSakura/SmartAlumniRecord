package com.szu.alumni.component.common.dto.post.common;

import com.szu.alumni.component.common.dto.post.response.TemplateConfigResponse;
import com.szu.alumni.component.common.dto.post.response.TemplateFieldResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 模板配置简化响应（用于发帖时返回给前端）
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "模板配置简化响应")
public class TemplateConfigInfo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "模板编码", example = "MARKET")
    private String templateCode;

    @Schema(description = "模板名称", example = "闲置集市")
    private String templateName;

    @Schema(description = "模板图标", example = "🏪")
    private String templateIcon;

    @Schema(description = "扩展字段列表，key为字段编码，value为字段信息")
    private Map<String, TemplateFieldInfo> fields;

    /**
     * 从完整的TemplateConfigResponse转换
     * 
     * @param config 完整的模板配置响应
     * @return 简化的模板配置响应
     */
    public static TemplateConfigInfo from(TemplateConfigResponse config) {
        // 将字段列表转换为Map，key为fieldCode
        Map<String, TemplateFieldInfo> fieldMap = null;
        if (config.getFields() != null) {
            fieldMap = config.getFields().stream()
                    .filter(TemplateFieldResponse::getIsEnabled)
                    .map(TemplateFieldInfo::from)
                    .collect(Collectors.toMap(
                            TemplateFieldInfo::getFieldCode,
                            field -> field
                    ));
        }

        return TemplateConfigInfo.builder()
                .templateCode(config.getTemplateCode())
                .templateName(config.getTemplateName())
                .templateIcon(config.getTemplateIcon())
                .fields(fieldMap)
                .build();
    }
}
