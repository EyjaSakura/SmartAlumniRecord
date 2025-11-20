package com.szu.alumni.component.common.dto.permission.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 权限响应DTO
 * 用于返回权限详细信息
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "权限响应")
public class PermissionResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 权限ID
     */
    @Schema(description = "权限ID", example = "1")
    private Long id;

    /**
     * 父权限ID（0表示顶级权限）
     */
    @Schema(description = "父权限ID（0表示顶级权限）", example = "0")
    private Long parentId;

    /**
     * 权限编码（唯一）
     */
    @Schema(description = "权限编码（唯一）", example = "post:create")
    private String permissionCode;

    /**
     * 权限名称
     */
    @Schema(description = "权限名称", example = "发布帖子")
    private String permissionName;

    /**
     * 权限类型（1-菜单，2-按钮，3-接口）
     */
    @Schema(description = "权限类型（1-菜单，2-按钮，3-接口）", example = "2", allowableValues = {"1", "2", "3"})
    private Integer permissionType;

    /**
     * 权限URL/接口路径
     */
    @Schema(description = "权限URL/接口路径", example = "/api/posts")
    private String url;

    /**
     * HTTP方法（GET、POST等）
     */
    @Schema(description = "HTTP方法（GET、POST等）", example = "POST")
    private String method;

    /**
     * 权限描述
     */
    @Schema(description = "权限描述", example = "发布新帖子")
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

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间", example = "2024-01-01 12:00:00")
    private LocalDateTime updateTime;
}


