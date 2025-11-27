package com.szu.alumni.component.common.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/26 20:55
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateCollegeAdminRequest {

    @Schema(description = "用户名", example = "CSSE_admin", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String username;

    @Schema(description = "学院id", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long collegeId;

    @Schema(description = "学院名称", example = "计算机科学与技术学院", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String collegeName;
}
