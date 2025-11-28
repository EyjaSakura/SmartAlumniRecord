package com.szu.alumni.component.common.dto.user.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 管理员用户详情
 *
 * @Author : Zys
 * @create 2025/11/28 13:26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminUserDetailsResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户名（唯一）", example = "zhangsan", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Schema(description = "昵称", example = "张三")
    private String nickname;

    @Schema(description = "头像URL", example = "https://example.com/avatar.jpg")
    private String avatar;

    @Schema(description = "真实姓名", example = "张三")
    private String realName;

    @Schema(description = "邮箱", example = "zhangsan@example.com")
    private String email;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;

    @Schema(description = "用户类型（1-学生，2-教师，3-校友 4-游客 5-管理员）", example = "1", allowableValues = {"1", "2", "3", "4", "5"})
    private Integer userType;

    // ==================== 个人信息 ====================

    @Schema(description = "个人简介/一句话介绍", example = "热爱编程的开发者")
    private String bio;

    @Schema(description = "QQ号", example = "123456789")
    private String qq;

    @Schema(description = "微信号", example = "wechat123")
    private String wechat;

    // ==================== 权限标识 ====================

    @Schema(description = "管理学院id (0-全部 -1 - 无数据权限 其它对应相应学院id)", example = "0")
    private Long collegeLeaderId;
}
