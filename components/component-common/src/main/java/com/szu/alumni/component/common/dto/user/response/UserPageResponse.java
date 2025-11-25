package com.szu.alumni.component.common.dto.user.response;

import com.szu.alumni.component.common.dto.role.response.RoleResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/22 19:55
 */
@Data
public class UserPageResponse {

    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "用户名（唯一）", example = "zhangsan", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Schema(description = "微信小程序OpenID")
    private String wxMpCode;

    @Schema(description = "头像URL", example = "https://example.com/avatar.jpg")
    private String avatar;

    @Schema(description = "用户类型（1-学生，2-教师，3-校友）", example = "1", allowableValues = {"1", "2", "3"})
    private Integer userType;

    @Schema(description = "用户角色列表")
    private List<RoleResponse> roles;
}
