package com.szu.alumni.component.common.entity.permission;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * 权限实体类
 * 对应数据库表：tb_permission
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("tb_permission")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "权限实体")
public class PermissionEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "父权限ID（0表示顶级权限）", example = "0")
    private Long parentId;

    @Schema(description = "权限编码（唯一）", example = "post:create", requiredMode = Schema.RequiredMode.REQUIRED)
    private String permissionCode;

    @Schema(description = "权限名称", example = "发布帖子", requiredMode = Schema.RequiredMode.REQUIRED)
    private String permissionName;

    @Schema(description = "权限类型（1-菜单，2-按钮，3-接口）", example = "2", allowableValues = {"1", "2", "3"})
    private Integer permissionType;

    @Schema(description = "权限URL/接口路径", example = "/api/posts")
    private String url;

    @Schema(description = "HTTP方法（GET、POST等）", example = "POST")
    private String method;

    @Schema(description = "权限描述", example = "发布新帖子")
    private String description;

    @Schema(description = "排序顺序", example = "1")
    private Integer sortOrder;

    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;
}

