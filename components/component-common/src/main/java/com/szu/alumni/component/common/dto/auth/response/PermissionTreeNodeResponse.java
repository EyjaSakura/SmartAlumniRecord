package com.szu.alumni.component.common.dto.auth.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 权限树节点响应DTO
 * 主要用于登录后返回权限标识树，指导前端动态渲染菜单与按钮
 * 
 * @author SmartAlumni
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermissionTreeNodeResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 权限ID
     */
    private Long id;

    /**
     * 父权限ID
     */
    private Long parentId;

    /**
     * 权限编码
     */
    private String permissionCode;

    /**
     * 权限名称
     */
    private String permissionName;

    /**
     * 权限类型
     */
    private Integer permissionType;

    /**
     * 访问路径
     */
    private String url;

    /**
     * 请求方法
     */
    private String method;

    /**
     * 权限描述
     */
    private String description;

    /**
     * 排序字段
     */
    private Integer sortOrder;

    /**
     * 角色是否拥有该权限
     */
    private Boolean hasPermission;

    /**
     * 状态（0-禁用，1-启用）
     */
    private Integer status;

    /**
     * 子权限列表
     * 使用默认初始化避免序列化时出现空指针
     */
    @Builder.Default
    private List<PermissionTreeNodeResponse> children = new ArrayList<>();
}

