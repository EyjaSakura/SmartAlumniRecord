package com.szu.alumni.framework.auth.context;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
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

    @Serial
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
     * 仅在用户为学院管理员角色下使用
     * 管理学院id (0-全部 -1 - 无数据权限 其它对应相应学院id)
     */
    private Long collegeLeaderId;

}

