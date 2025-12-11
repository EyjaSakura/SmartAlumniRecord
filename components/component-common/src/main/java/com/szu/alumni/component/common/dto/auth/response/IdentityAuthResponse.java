package com.szu.alumni.component.common.dto.auth.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/11 11:48
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class IdentityAuthResponse {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "认证状态：UNVERIFIED-未认证, PENDING-待审核, VERIFIED-已认证",
            example = "UNVERIFIED",
            allowableValues = {"UNVERIFIED", "PENDING", "VERIFIED"})
    private String authStatus;

    @Schema(description = "累计发起认证次数（包括被拒绝后重新发起）", example = "0")
    private Integer attemptCount;

    @Schema(description = "允许的最大认证次数，默认3次", example = "3")
    private Integer maxAttempts;

    @Schema(description = "当前进行中的认证请求ID（状态为PENDING时有效）0 表示无正在处理的认证请求")
    private Long currentRequestId;

    @Schema(description = "认证通过时间")
    private LocalDateTime verifiedTime;

    @Schema(description = "认证请求列表 包含所有发起的认证请求 包含请求状态：PENDING-待审核, APPROVED-已通过, REJECTED-已拒绝")
    private List<IdentityAuthRequestResponse> requests;
}
