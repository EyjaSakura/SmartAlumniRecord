package com.szu.alumni.component.common.dto.permission.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 权限查询请求DTO
 * 用于分页查询权限列表
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "权限查询请求")
public class PermissionQueryRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 当前页码（从1开始）
     */
    @Schema(description = "当前页码（从1开始）", example = "1")
    private Long current;

    /**
     * 每页大小
     */
    @Schema(description = "每页大小", example = "10")
    private Long size;

    /**
     * 父权限ID（可选，用于查询子权限）
     */
    @Schema(description = "父权限ID（可选，用于查询子权限）", example = "0")
    private Long parentId;

    /**
     * 权限编码（模糊查询）
     */
    @Schema(description = "权限编码（模糊查询）", example = "post")
    private String permissionCode;

    /**
     * 权限名称（模糊查询）
     */
    @Schema(description = "权限名称（模糊查询）", example = "帖子")
    private String permissionName;

    /**
     * 权限类型（1-菜单，2-按钮，3-接口）
     */
    @Schema(description = "权限类型（1-菜单，2-按钮，3-接口）", example = "2", allowableValues = {"1", "2", "3"})
    private Integer permissionType;

    /**
     * 状态（0-禁用，1-启用）
     */
    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;
}


