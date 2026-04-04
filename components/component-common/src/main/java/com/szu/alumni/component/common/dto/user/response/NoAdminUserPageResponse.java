package com.szu.alumni.component.common.dto.user.response;

import com.szu.alumni.component.common.dto.alumni.response.AlumniPageResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/22 19:55
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NoAdminUserPageResponse {

    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "用户名（唯一）", example = "zhangsan", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Schema(description = "真实姓名", example = "张三")
    private String realName;

    @Schema(description = "性别（0-未知，1-男，2-女）", example = "1", allowableValues = {"0", "1", "2"})
    private Integer gender;

    @Schema(description = "头像URL", example = "https://example.com/avatar.jpg")
    private String avatar;

    @Schema(description = "用户类型（1-学生，2-教师，3-校友）", example = "1", allowableValues = {"1", "2", "3"})
    private Integer userType;

    @Schema(description = "邮箱", example = "zhangsan@example.com")
    private String email;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "当前工作单位", example = "腾讯科技")
    private String companyName;

    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;

    @Schema(description = "校友档案信息")
    List<AlumniPageResponse> alumniInfos;


}
