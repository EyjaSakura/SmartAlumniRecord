package com.szu.alumni.component.common.entity.post;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.dto.post.request.TemplateConfigRequest;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;

/**
 * 帖子模板配置实体
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("tb_post_template_config")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "帖子模板配置实体")
public class PostTemplateConfigEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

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

    public static PostTemplateConfigEntity from(TemplateConfigRequest request) {
        return PostTemplateConfigEntity.builder()
                .templateCode(request.getTemplateCode())
                .templateName(request.getTemplateName())
                .templateIcon(request.getTemplateIcon())
                .templateDesc(request.getTemplateDesc())
                .sortOrder(request.getSortOrder())
                .isEnabled(request.getIsEnabled())
                .build();
    }
}
