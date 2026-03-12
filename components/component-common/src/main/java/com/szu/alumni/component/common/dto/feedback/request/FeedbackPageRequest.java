package com.szu.alumni.component.common.dto.feedback.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 反馈分页查询请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "反馈分页查询请求")
public class FeedbackPageRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户 ID（内部使用，查询我的反馈时设置）
     */
    @Schema(hidden = true)
    private Long userId;

    /**
     * 当前页码
     */
    @Schema(description = "当前页码", example = "1")
    private Integer current = 1;

    /**
     * 每页大小
     */
    @Schema(description = "每页大小", example = "10")
    private Integer size = 10;

    /**
     * 反馈类型（1-建议，2-BUG，3-投诉，4-其他）
     */
    @Schema(description = "反馈类型", example = "1", allowableValues = {"1", "2", "3", "4"})
    private Integer type;

    /**
     * 状态（0-未读，1-已读，2-已处理）
     */
    @Schema(description = "状态", example = "0", allowableValues = {"0", "1", "2"})
    private Integer status;

    /**
     * 是否星标（0-否，1-是）
     */
    @Schema(description = "是否星标", example = "0", allowableValues = {"0", "1"})
    private Integer star;
}
