package com.szu.alumni.component.common.dto.post.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论响应对象（顶级评论）
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(description = "评论响应对象")
public class TopCommentResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "评论ID", example = "1")
    private Long commentId;

    @Schema(description = "帖子ID", example = "1")
    private Long postId;

    @Schema(description = "评论用户ID", example = "123")
    private Long userId;

    @Schema(description = "昵称", example = "小张")
    private String nickname;

    @Schema(description = "头像", example = "http://example.com/avatar.jpg")
    private String avatar;

    @Schema(description = "评论内容", example = "说得很对！")
    private String content;

    @Schema(description = "评论图片列表", example = "[\"http://example.com/1.jpg\"]")
    private List<String> images;

    @Schema(description = "点赞数", example = "10")
    private Integer likeCount;

    @Schema(description = "当前用户是否已点赞", example = "true")
    private Boolean liked;

    @Schema(description = "回复数量", example = "3")
    private Integer replyCount;

    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;

    @Schema(description = "是否是置顶评论（没有或仅有一条）", example = "true")
    private Boolean isTopComment;

}

