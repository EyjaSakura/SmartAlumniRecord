package com.szu.alumni.component.common.entity.role;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * 角色实体类
 * 对应数据库表：tb_role
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_role")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Schema(description = "角色实体")
public class RoleEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "角色编码（唯一）", example = "ADMIN", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleCode;

    @Schema(description = "角色名称", example = "管理员", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleName;

    @Schema(description = "角色描述", example = "系统管理员，拥有所有权限")
    private String description;

    @Schema(description = "排序顺序", example = "1")
    private Integer sortOrder;

    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;
}

