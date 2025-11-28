package com.szu.alumni.component.common.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/11/28 13:55
 */

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "管理员用户更新参数 只允许修改一些信息")
public class AdminUserUpdateRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull
    private Long id;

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

    // ==================== 个人信息 ====================

    @Schema(description = "个人简介/一句话介绍", example = "热爱编程的开发者")
    private String bio;

    @Schema(description = "QQ号", example = "123456789")
    private String qq;

    @Schema(description = "微信号", example = "wechat123")
    private String wechat;

}
