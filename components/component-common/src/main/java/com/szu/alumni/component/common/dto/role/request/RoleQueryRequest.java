package com.szu.alumni.component.common.dto.role.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 角色查询请求DTO
 * 用于分页查询角色列表
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "角色查询请求")
public class RoleQueryRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 当前页码（从1开始）
     */
    @Schema(description = "当前页码（从1开始）", example = "1")
    private Long current = 1L;

    /**
     * 每页大小
     */
    @Schema(description = "每页大小", example = "10")
    private Long size = 10L;

    /**
     * 角色编码（模糊查询）
     */
    @Schema(description = "角色编码（模糊查询）", example = "ADMIN")
    private String roleCode;

    /**
     * 角色名称（模糊查询）
     */
    @Schema(description = "角色名称（模糊查询）", example = "管理员")
    private String roleName;

    /**
     * 状态（0-禁用，1-启用）
     */
    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;
}

