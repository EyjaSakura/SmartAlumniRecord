package com.szu.alumni.component.common.dto.post.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * AI生成帖子请求
 *
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "AI生成帖子请求")
public class PostGenerateRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "帖子提示词（主题/需求描述）", requiredMode = Schema.RequiredMode.REQUIRED,
            example = "微风、阳光、开满花的小路，走在校园里，心情都跟着变温柔。平凡的日子里，也藏着好多小美好。")
    @NotBlank(message = "提示词不能为空")
    private String prompt;

    @Schema(description = "模板编码（不传则由AI自动从启用模板中选择）", example = "NORMAL")
    private String templateCode;

    @Schema(description = "图片链接列表（可选，若传入则会生成image内容块）")
    private List<String> imageUrls;
}
