package com.szu.alumni.component.common.dto.college.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/26 20:19
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateCollegeRequest {

    @Schema(description = "学院名称", example = "计算机学院", requiredMode = Schema.RequiredMode.REQUIRED)
    private String collegeName;

    @Schema(description = "学院简介", example = "计算机学院成立于...")
    private String description;

    @Schema(description = "学院Logo", example = "https://example.com/logo.jpg")
    private String logo;

    @Schema(description = "联系电话", example = "0755-12345678")
    private String contactPhone;

    @Schema(description = "联系邮箱", example = "cs@university.edu.cn")
    private String email;

    @Schema(description = "学院地址", example = "教学楼A座")
    private String address;

    @Schema(description = "学院网址", example = "https://www.university.edu.cn/college/cs")
    private String url;

    @Schema(description = "管理员账号，会自动创建新的账号", example = "CSSE_admin")
    private String adminAccount;

    @Schema(description = "排序顺序", example = "1")
    private Integer sortOrder;

    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;

}
