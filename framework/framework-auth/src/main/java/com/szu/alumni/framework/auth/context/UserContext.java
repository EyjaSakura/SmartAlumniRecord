package com.szu.alumni.framework.auth.context;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 用户上下文信息
 * 存储当前登录用户的基本信息
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserContext implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 角色列表（多个角色用逗号分隔）
     */
    private String roles;

    /**
     * 权限列表（多个权限用逗号分隔）
     */
    private String permissions;
}

