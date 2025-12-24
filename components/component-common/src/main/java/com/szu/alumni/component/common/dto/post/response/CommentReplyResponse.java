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
 * 评论回复响应对象（次级回复）
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(description = "评论回复响应对象")
public class CommentReplyResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "评论ID", example = "1")
    private Long commentId;

    @Schema(description = "父评论ID", example = "100")
    private Long parentId;

    @Schema(description = "评论用户ID", example = "123")
    private Long userId;

    @Schema(description = "用户名", example = "zhangsan")
    private String username;

    @Schema(description = "昵称", example = "小张")
    private String nickname;

    @Schema(description = "头像", example = "http://example.com/avatar.jpg")
    private String avatar;

    @Schema(description = "回复目标用户ID", example = "456")
    private Long replyToUserId;

    @Schema(description = "回复目标用户名", example = "lisi")
    private String replyToUsername;

    @Schema(description = "回复目标昵称", example = "小李")
    private String replyToNickname;

    @Schema(description = "评论内容", example = "我也觉得")
    private String content;

    @Schema(description = "评论图片列表", example = "[]")
    private List<String> images;

    @Schema(description = "点赞数", example = "2")
    private Integer likeCount;

    @Schema(description = "当前用户是否已点赞", example = "false")
    private Boolean liked;

    @Schema(description = "创建时间", example = "2024-01-01 12:05:00")
    private LocalDateTime createTime;

    @Schema(description = "是否可撤销（2分钟内）", example = "false")
    private Boolean canDelete;
}

