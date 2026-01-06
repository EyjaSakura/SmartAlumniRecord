package com.szu.alumni.component.common.dto.post.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/5 15:00
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "一级评论回复评论分页查询请求")
public class ReplyCommentPageRequest {

    @Schema(description = "帖子ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long postId;

    @Schema(description = "一级评论ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long rootId;

    @Schema(description = "当前页码")
    private Integer current;

    @Schema(description = "每页大小")
    private Integer size;
}
