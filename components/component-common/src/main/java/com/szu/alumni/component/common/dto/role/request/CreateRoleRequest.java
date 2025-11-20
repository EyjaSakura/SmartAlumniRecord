package com.szu.alumni.component.common.dto.role.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 创建角色请求DTO
 * 用于创建新的角色
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "创建角色请求")
public class CreateRoleRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 角色编码（唯一）
     */
    @NotBlank(message = "角色编码不能为空")
    @Schema(description = "角色编码（唯一）", example = "ADMIN", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleCode;

    /**
     * 角色名称
     */
    @NotBlank(message = "角色名称不能为空")
    @Schema(description = "角色名称", example = "管理员", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleName;

    /**
     * 角色描述
     */
    @Schema(description = "角色描述", example = "系统管理员，拥有所有权限")
    private String description;

    /**
     * 排序顺序
     */
    @Schema(description = "排序顺序", example = "1")
    private Integer sortOrder;

    /**
     * 状态（0-禁用，1-启用）
     */
    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;
}

