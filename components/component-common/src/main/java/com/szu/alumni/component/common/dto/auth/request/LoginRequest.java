package com.szu.alumni.component.common.dto.auth.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 登录请求DTO
 * 
 * @author SmartAlumniRecord
 */
@Data
@Schema(description = "用户登录请求体")
public class LoginRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "密码")
    private String password;

    @Schema(description = "微信小程序登录凭证")
    private String wxMpCode;
}