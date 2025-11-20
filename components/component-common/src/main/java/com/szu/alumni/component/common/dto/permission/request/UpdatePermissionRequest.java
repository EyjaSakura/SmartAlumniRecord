package com.szu.alumni.component.common.dto.permission.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 更新权限请求DTO
 * 用于更新现有权限信息
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "更新权限请求")
public class UpdatePermissionRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 权限ID
     */
    @NotNull(message = "权限ID不能为空")
    @Schema(description = "权限ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    /**
     * 父权限ID（0表示顶级权限）
     */
    @Schema(description = "父权限ID（0表示顶级权限）", example = "0")
    private Long parentId;

    /**
     * 权限编码（唯一）
     */
    @NotBlank(message = "权限编码不能为空")
    @Schema(description = "权限编码（唯一）", example = "post:create", requiredMode = Schema.RequiredMode.REQUIRED)
    private String permissionCode;

    /**
     * 权限名称
     */
    @NotBlank(message = "权限名称不能为空")
    @Schema(description = "权限名称", example = "发布帖子", requiredMode = Schema.RequiredMode.REQUIRED)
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
}


