package com.szu.alumni.component.common.dto.post.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 发布评论请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "发布评论请求")
public class CommentPublishRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "父评论ID（0或null表示顶级评论）", example = "0")
    private Long parentId;

    @Schema(description = "回复目标用户ID（二级回复时必填）", example = "123")
    private Long replyToUserId;

    @Schema(description = "评论内容", example = "说得很对！", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论内容不能超过1000字符")
    private String content;

    @Schema(description = "评论图片URL列表（最多3张）", example = "[\"http://example.com/1.jpg\"]")
    @Size(max = 3, message = "评论图片最多3张")
    private List<String> images;
}

