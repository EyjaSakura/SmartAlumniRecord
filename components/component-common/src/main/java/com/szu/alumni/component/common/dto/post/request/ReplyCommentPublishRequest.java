package com.szu.alumni.component.common.dto.post.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/5 17:31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "发布回复评论请求")
public class ReplyCommentPublishRequest {

    @Schema(description = "帖子ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long postId;

    @Schema(description = "一级评论ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long rootId;

    @Schema(description = "回复评论ID", example = "1")
    private Long parentId;

    @Schema(description = "评论内容", example = "说得很对！", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论内容不能超过1000字符")
    private String content;

    @Schema(description = "评论图片URL列表（最多3张）", example = "[\"http://example.com/1.jpg\"]")
    @Size(max = 3, message = "评论图片最多3张")
    private List<String> images;
}
