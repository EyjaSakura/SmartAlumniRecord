package com.szu.alumni.component.common.dto.auth.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/11 12:34
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class IdentityAuthSubmitRequest {

    @Schema(description = "认证身份 1-学生，2-教师，3-校友",
            example = "1",
            allowableValues = {"1", "2", "3"})
    @NotNull
    private Integer identity;

    @Schema(description = "邀请码,可选", example = "INVITE1234567890")
    private String inviteCode;

    @Schema(description = "上传的认证信息（各种图片，以列表形式存储url）")
    private List<String> info;
}
