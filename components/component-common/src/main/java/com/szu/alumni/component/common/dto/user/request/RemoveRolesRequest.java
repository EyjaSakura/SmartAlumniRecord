package com.szu.alumni.component.common.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 移除角色请求DTO
 * 用于移除用户的角色
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "移除角色请求")
public class RemoveRolesRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    /**
     * 角色ID列表
     */
    @NotEmpty(message = "角色ID列表不能为空")
    @Schema(description = "角色ID列表", example = "[2]", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> roleIds;
}

