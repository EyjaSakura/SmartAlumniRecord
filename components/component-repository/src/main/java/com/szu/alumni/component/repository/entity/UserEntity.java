package com.szu.alumni.component.repository.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户实体类
 * 对应数据库表：tb_user
 * 
 * @author SmartAlumniRecord
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tb_user")
public class UserEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码（加密后）
     */
    private String password;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 性别（0-未知，1-男，2-女）
     */
    private Integer gender;

    /**
     * 状态（0-禁用，1-启用）
     */
    private Integer status;

    /**
     * 角色列表（多个角色用逗号分隔）
     */
    private String roles;
}

