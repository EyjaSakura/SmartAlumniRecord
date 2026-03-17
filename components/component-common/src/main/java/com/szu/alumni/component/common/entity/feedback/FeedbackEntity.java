package com.szu.alumni.component.common.entity.feedback;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import com.szu.alumni.component.common.handler.StringListTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.util.List;

/**
 * 用户反馈实体类
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName(value = "tb_feedback", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户反馈实体")
public class FeedbackEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户 ID", example = "1")
    @TableField("user_id")
    private Long userId;

    @Schema(description = "联系方式 (手机/邮箱)", example = "13800138000")
    @TableField("contact")
    private String contact;

    @Schema(description = "类型:1 建议 2BUG 3 投诉 4 其他", example = "1", allowableValues = {"1", "2", "3", "4"})
    @TableField("type")
    @Builder.Default
    private Integer type = 1;

    @Schema(description = "反馈内容", example = "详细描述问题...", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField("content")
    private String content;

    @Schema(description = "图片 URL 数组", example = "[\"http://example.com/1.jpg\"]")
    @TableField(value = "images", typeHandler = StringListTypeHandler.class)
    private List<String> images;

    @Schema(description = "状态:0 未读 1 已读 2 已处理", example = "0", allowableValues = {"0", "1", "2"})
    @TableField("status")
    @Builder.Default
    private Integer status = 0;

    @Schema(description = "是否星标 0 否 1 是", example = "0", allowableValues = {"0", "1"})
    @TableField("star")
    @Builder.Default
    private Integer star = 0;

    @Schema(description = "后台回复内容", example = "已收到您的反馈，我们会尽快处理")
    @TableField("reply")
    private String reply;
}
