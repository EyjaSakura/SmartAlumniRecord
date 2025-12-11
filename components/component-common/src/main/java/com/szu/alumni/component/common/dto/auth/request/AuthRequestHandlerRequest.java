package com.szu.alumni.component.common.dto.auth.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/11 14:42
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthRequestHandlerRequest {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "处理结果：APPROVED-已通过, REJECTED-已拒绝",
            example = "APPROVED",
            allowableValues = {"APPROVED", "REJECTED"})
    @NotBlank
    private String result;

    @Schema(description = "拒绝原因（result为REJECTED时必填）", example = "证件不清晰")
    private String rejectReason;
}
