package com.szu.alumni.component.common.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 更新用户角色请求DTO
 * 用于更新用户的角色（覆盖式更新）
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "更新用户角色请求")
public class UpdateUserRolesRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    /**
     * 角色ID列表（会覆盖用户现有的所有角色）
     */
    @NotNull(message = "角色ID列表不能为空")
    @Schema(description = "角色ID列表", example = "[1, 3, 5]", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> roleIds;
}

