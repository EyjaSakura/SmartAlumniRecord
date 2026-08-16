package com.szu.alumni.component.common.entity.post;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 帖子打赏记录实体（一帖一用户一次）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_post_tip")
@Schema(description = "帖子打赏记录实体")
public class PostTipEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "帖子ID")
    private Long postId;

    @Schema(description = "打赏人用户ID")
    private Long userId;

    @Schema(description = "帖子作者（收款人）用户ID")
    private Long authorId;

    @Schema(description = "打赏积分（正数）")
    private Integer amount;

    @Schema(description = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
