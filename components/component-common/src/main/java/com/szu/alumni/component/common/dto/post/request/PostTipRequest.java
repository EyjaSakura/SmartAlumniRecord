package com.szu.alumni.component.common.dto.post.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 帖子打赏请求
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "帖子打赏请求")
public class PostTipRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "打赏积分（正整数）", example = "20", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "打赏金额不能为空")
    @Min(value = 1, message = "打赏金额至少为1")
    @Max(value = 10000, message = "打赏金额不能超过10000")
    private Integer amount;
}
