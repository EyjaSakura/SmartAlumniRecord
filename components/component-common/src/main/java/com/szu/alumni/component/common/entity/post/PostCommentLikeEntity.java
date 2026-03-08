package com.szu.alumni.component.common.entity.post;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 评论点赞实体类
 * 记录用户对评论的点赞关系
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_post_comment_like")
@Schema(description = "评论点赞实体")
public class PostCommentLikeEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID", example = "1")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "评论ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long commentId;

    @Schema(description = "点赞用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    public static PostCommentLikeEntity from(Long commentId, Long userId) {
        return PostCommentLikeEntity.builder()
                .commentId(commentId)
                .userId(userId)
                .build();
    }
}

