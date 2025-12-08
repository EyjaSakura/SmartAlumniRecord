package com.szu.alumni.component.common.dto.profile.request;

import com.szu.alumni.component.common.dto.location.request.LocationUpdateRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/7 12:03
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateProfileRequest {

    @Schema(description = "昵称", example = "张三")
    private String nickname;

    @Schema(description = "头像URL", example = "https://example.com/avatar.jpg")
    private String avatar;

    @Schema(description = "邮箱", example = "zhangsan@example.com")
    private String email;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "性别（0-未知，1-男，2-女）", example = "1", allowableValues = {"0", "1", "2"})
    private Integer gender;

    @Schema(description = "真实姓名", example = "张三")
    private String realName;

    // ==================== 工作信息 ====================

    @Schema(description = "当前工作单位", example = "腾讯科技")
    private String companyName;

    @Schema(description = "职位", example = "Java开发工程师")
    private String jobTitle;

    @Schema(description = "所在行业", example = "互联网")
    private String industry;

    // ==================== 个人信息 ====================

    @Schema(description = "个人简介/一句话介绍", example = "热爱编程的开发者")
    private String bio;

    @Schema(description = "生日", example = "2000-01-01")
    private LocalDate birthday;

    @Schema(description = "QQ号", example = "123456789")
    private String qq;

    @Schema(description = "微信号", example = "wechat123")
    private String wechat;

    @Schema(description = "位置信息更新请求")
    private LocationUpdateRequest locationUpdateRequest;

}
