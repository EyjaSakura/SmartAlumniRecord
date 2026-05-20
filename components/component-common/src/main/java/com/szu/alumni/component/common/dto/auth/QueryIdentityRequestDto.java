package com.szu.alumni.component.common.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/19 13:45
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class QueryIdentityRequestDto {

    @Schema(description = "当前页码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer current;

    @Schema(description = "每页大小", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    private Integer size;

    @Schema(description = "用户id")
    private List<Long> userIds;

    @Schema(description = "认证身份 1-学生，2-教师，3-校友",
            example = "1",
            allowableValues = {"1", "2", "3"})
    private Long identity;

    @Schema(description = "状态：PENDING-待审核, APPROVED-已通过, REJECTED-已拒绝",
            example = "PENDING",
            allowableValues = {"PENDING", "APPROVED", "REJECTED"})
    private String status;
}
