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
@Schema(description = "发布一级评论请求")
public class TopCommentPublishRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "帖子ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long postId;

    @Schema(description = "评论内容", example = "说得很对！", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论内容不能超过1000字符")
    private String content;

    @Schema(description = "评论图片URL列表（最多3张）", example = "[\"http://example.com/1.jpg\"]")
    @Size(max = 3, message = "评论图片最多3张")
    private List<String> images;
}

