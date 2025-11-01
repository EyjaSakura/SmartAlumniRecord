package com.szu.alumni.component.common.entity.user;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "用户实体")
public class UserEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 用户名
     */
    @Schema(description = "用户名（唯一）", example = "zhangsan", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    /**
     * 密码（加密后）
     */
    @Schema(description = "密码（加密后）", example = "$2a$10$...", requiredMode = Schema.RequiredMode.REQUIRED, accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;

    /**
     * 昵称
     */
    @Schema(description = "昵称", example = "张三")
    private String nickname;

    /**
     * 头像URL
     */
    @Schema(description = "头像URL", example = "https://example.com/avatar.jpg")
    private String avatar;

    /**
     * 邮箱
     */
    @Schema(description = "邮箱", example = "zhangsan@example.com")
    private String email;

    /**
     * 手机号
     */
    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    /**
     * 性别（0-未知，1-男，2-女）
     */
    @Schema(description = "性别（0-未知，1-男，2-女）", example = "1", allowableValues = {"0", "1", "2"})
    private Integer gender;

    /**
     * 状态（0-禁用，1-启用）
     */
    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;

    /**
     * 角色列表（多个角色用逗号分隔）
     */
    @Schema(description = "角色列表（多个角色用逗号分隔）", example = "user,admin")
    private String roles;
}