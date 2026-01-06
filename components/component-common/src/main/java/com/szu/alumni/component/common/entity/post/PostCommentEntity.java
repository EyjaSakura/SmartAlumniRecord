package com.szu.alumni.component.common.entity.post;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import com.szu.alumni.framework.mybatis.handler.StringListTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.util.List;

/**
 * 帖子评论实体类
 * 采用二级评论结构：顶级评论 + 次级回复
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("tb_post_comment")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "帖子评论实体")
public class PostCommentEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "帖子ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long postId;

    @Schema(description = "评论用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "一级评论ID（锚点）(0表示本身属于顶级评论)", example = "0")
    private Long rootId;

    @Schema(description = "父评论ID（0表示顶级评论）", example = "0")
    @Builder.Default
    private Long parentId = 0L;

    @Schema(description = "回复目标用户ID（二级回复时使用）", example = "2")
    private Long replyToUserId;

    @Schema(description = "评论内容", example = "说得很对！", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    @Schema(description = "评论图片URL列表（JSON数组格式，最多3张）", example = "[\"http://example.com/1.jpg\"]")
    @TableField(value = "images", typeHandler = StringListTypeHandler.class)
    private List<String> images;

    @Schema(description = "点赞数", example = "10")
    @Builder.Default
    private Integer likeCount = 0;

    @Schema(description = "子评论数", example = "5")
    @Builder.Default
    private Integer replyCount = 0;

    @Schema(description = "热度分", example = "0.85")
    private Double hotScore;

    @Schema(description = "评论层级路径：00001.00002.00003", example = "00001.00002.00003")
    private String path;

    @Schema(description = "状态（0-已删除，1-正常，2-已屏蔽）", example = "1", allowableValues = {"0", "1", "2"})
    @Builder.Default
    private Integer status = 1;
}

