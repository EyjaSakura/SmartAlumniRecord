package com.szu.alumni.component.common.dto.user.response;

import com.szu.alumni.component.common.dto.role.response.RoleResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/11/28 13:12
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserPageResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "用户名（唯一）", example = "zhangsan", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Schema(description = "头像URL", example = "https://example.com/avatar.jpg")
    private String avatar;

    @Schema(description = "用户类型（1-学生，2-教师，3-校友 4-游客 5-管理员）", example = "1", allowableValues = {"1", "2", "3", "4", "5"})
    private Integer userType;

    @Schema(description = "用户角色列表")
    private List<RoleResponse> roles;

    @Schema(description = "管理学院的id")
    private Long collegeLeaderId;
}
