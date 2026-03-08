package com.szu.alumni.component.common.dto.post.request;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/8 13:37
 */

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 一级评论 置顶or取消置顶操作请求
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TopCommentActionRequest {

    @Schema(description = "帖子ID")
    @NotNull
    private Long postId;

    @Schema(description = "评论ID")
    @NotNull
    private Long commentId;
}
