package com.szu.alumni.component.common.dto.feedback.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 提交反馈请求
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "提交反馈请求")
public class SubmitFeedbackRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 反馈类型（1-建议，2-BUG，3-投诉，4-其他）
     */
    @NotNull(message = "反馈类型不能为空")
    @Schema(description = "反馈类型（1-建议，2-BUG，3-投诉，4-其他）",
            example = "1", allowableValues = {"1", "2", "3", "4"}, requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer type;

    /**
     * 联系方式（可选）
     */
    @Schema(description = "联系方式（手机/邮箱）", example = "13800138000")
    private String contact;

    /**
     * 反馈内容
     */
    @NotBlank(message = "反馈内容不能为空")
    @Schema(description = "反馈内容", example = "详细描述问题...", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    /**
     * 图片列表（可选）
     */
    @Schema(description = "图片 URL 列表", example = "[\"https://example.com/img1.jpg\"]")
    private List<String> images;
}
