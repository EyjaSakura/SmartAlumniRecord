package com.szu.alumni.component.common.dto.feedback.response;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/3/12 19:09
 */
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 反馈响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "反馈响应")
public class FeedbackResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 反馈 ID
     */
    @Schema(description = "反馈 ID", example = "1")
    private Long id;

    /**
     * 用户 ID
     */
    @Schema(description = "用户 ID", example = "1")
    private Long userId;

    /**
     * 用户名
     */
    @Schema(description = "用户名", example = "zhangsan")
    private String username;

    /**
     * 昵称
     */
    @Schema(description = "昵称", example = "张三")
    private String nickname;

    /**
     * 头像 URL
     */
    @Schema(description = "头像 URL", example = "https://example.com/avatar.jpg")
    private String avatar;

    /**
     * 联系方式
     */
    @Schema(description = "联系方式", example = "13800138000")
    private String contact;

    /**
     * 反馈类型（1-建议，2-BUG，3-投诉，4-其他）
     */
    @Schema(description = "反馈类型", example = "1", allowableValues = {"1", "2", "3", "4"})
    private Integer type;

    /**
     * 反馈内容
     */
    @Schema(description = "反馈内容", example = "详细描述问题...")
    private String content;

    /**
     * 图片列表
     */
    @Schema(description = "图片 URL 列表")
    private List<String> images;

    /**
     * 状态（0-未读，1-已读，2-已处理）
     */
    @Schema(description = "状态,用户端不展示", example = "0", allowableValues = {"0", "1", "2"})
    private Integer status;

    /**
     * 是否星标（0-否，1-是）
     */
    @Schema(description = "是否星标,用户端不展示", example = "0", allowableValues = {"0", "1"})
    private Integer star;

    /**
     * 回复内容
     */
    @Schema(description = "后台回复内容", example = "已收到您的反馈，我们会尽快处理")
    private String reply;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", example = "2024-01-01 10:00:00")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间", example = "2024-01-01 12:00:00")
    private LocalDateTime updateTime;
}
