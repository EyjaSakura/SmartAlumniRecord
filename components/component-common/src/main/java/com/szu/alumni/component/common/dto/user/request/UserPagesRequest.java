package com.szu.alumni.component.common.dto.user.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/22 20:00
 */
@Data
public class UserPagesRequest {

    @Schema(description = "当前页码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer current;

    @Schema(description = "每页大小", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    private Integer size;

    @Schema(description = "真实姓名", example = "张三")
    private String realName;

    @Schema(description = "用户类型（1-学生，2-教师，3-校友 4-游客 5-管理员）", example = "1", allowableValues = {"1", "2", "3", "4", "5"})
    private Integer userType;

    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;
}
