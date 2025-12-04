package com.szu.alumni.component.common.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 19:10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BindUserAlumniRequest {

    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long userId;

    @Schema(description = "校友ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long alumniId;
}
