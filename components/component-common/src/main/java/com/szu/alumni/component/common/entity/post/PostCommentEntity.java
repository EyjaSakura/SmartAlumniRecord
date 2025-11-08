package com.szu.alumni.component.common.entity.post;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 帖子评论实体类
 * 对应数据库表：tb_post_comment
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_post_comment")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "帖子评论实体")
public class PostCommentEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "帖子ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long postId;

    @Schema(description = "评论用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "父评论ID（0表示顶级评论）", example = "0")
    private Long parentId;

    @Schema(description = "回复目标用户ID", example = "2")
    private Long replyToUserId;

    @Schema(description = "评论内容", example = "说得很对！", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    @Schema(description = "评论图片URL列表（JSON数组格式）", example = "[\"http://example.com/1.jpg\"]")
    private String images;

    @Schema(description = "点赞数", example = "10")
    private Integer likeCount;

    @Schema(description = "状态（0-已删除，1-正常，2-已屏蔽）", example = "1", allowableValues = {"0", "1", "2"})
    private Integer status;
}

