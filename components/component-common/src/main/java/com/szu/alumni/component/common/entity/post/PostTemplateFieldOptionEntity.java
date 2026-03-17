package com.szu.alumni.component.common.entity.post;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.dto.post.request.TemplateFieldOptionRequest;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;

/**
 * 帖子模板字段选项实体
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("tb_post_template_field_option")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "帖子模板字段选项实体")
public class PostTemplateFieldOptionEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "选项分组", example = "marketType")
    private String optionGroup;

    @Schema(description = "选项值", example = "SELL")
    private String optionValue;

    @Schema(description = "选项标签", example = "出售")
    private String optionLabel;

    @Schema(description = "选项图标", example = "🏪")
    private String optionIcon;

    @Schema(description = "排序号", example = "1")
    private Integer sortOrder;

    @Schema(description = "是否启用", example = "true")
    private Boolean isEnabled;

    /**
     * 从请求转换为实体
     * 
     * @param request 字段选项请求
     * @return 字段选项实体
     */
    public static PostTemplateFieldOptionEntity from(TemplateFieldOptionRequest request) {
        return PostTemplateFieldOptionEntity.builder()
                .optionGroup(request.getOptionGroup())
                .optionValue(request.getOptionValue())
                .optionLabel(request.getOptionLabel())
                .optionIcon(request.getOptionIcon())
                .sortOrder(request.getSortOrder())
                .isEnabled(request.getIsEnabled())
                .build();
    }
}
