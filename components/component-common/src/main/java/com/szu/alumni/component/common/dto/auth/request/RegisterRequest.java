package com.szu.alumni.component.common.dto.auth.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 注册请求DTO
 *
 * @author SmartAlumniRecord
 */
@Data
@Schema(description = "用户注册请求体")
public class RegisterRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotBlank(message = "用户名不能为空")
    @Schema(description = "用户名（登录账号）", requiredMode = Schema.RequiredMode.REQUIRED, example = "zhangsan123")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码（需符合格式要求）", requiredMode = Schema.RequiredMode.REQUIRED, example = "Zhang@123")
    private String password;

    @NotBlank(message = "昵称不能为空")
    @Schema(description = "用户昵称（显示用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    private String nickname;
}