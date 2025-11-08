package com.szu.alumni.component.common.entity.user;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 用户实体类
 * 对应数据库表：tb_user
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_user")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户实体")
public class UserEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    // ==================== 基础信息 ====================
    
    @Schema(description = "用户名（唯一）", example = "zhangsan", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Schema(description = "密码（加密后）", example = "$2a$10$...", requiredMode = Schema.RequiredMode.REQUIRED, accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;

    @Schema(description = "微信小程序OpenID")
    private String wxMpCode;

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

    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;

    // ==================== 校友录相关字段 ====================
    
    @Schema(description = "真实姓名", example = "张三")
    private String realName;

    @Schema(description = "学号/工号", example = "2020001")
    private String studentId;

    @Schema(description = "用户类型（1-学生，2-教师，3-校友）", example = "1", allowableValues = {"1", "2", "3"})
    private Integer userType;

    @Schema(description = "入学年份", example = "2020")
    private Integer admissionYear;

    @Schema(description = "毕业年份", example = "2024")
    private Integer graduationYear;

    @Schema(description = "专业", example = "计算机科学与技术")
    private String major;

    // ==================== 工作信息 ====================
    
    @Schema(description = "当前工作单位", example = "腾讯科技")
    private String companyName;

    @Schema(description = "职位", example = "Java开发工程师")
    private String jobTitle;

    @Schema(description = "所在行业", example = "互联网")
    private String industry;

    // ==================== 联系信息 ====================
    
    @Schema(description = "省份", example = "广东省")
    private String province;

    @Schema(description = "城市", example = "深圳市")
    private String city;

    @Schema(description = "区/县", example = "南山区")
    private String district;

    @Schema(description = "详细地址", example = "科技园路1号")
    private String address;

    @Schema(description = "经度", example = "113.123456")
    private BigDecimal longitude;

    @Schema(description = "纬度", example = "23.123456")
    private BigDecimal latitude;

    // ==================== 个人信息 ====================
    
    @Schema(description = "个人简介/一句话介绍", example = "热爱编程的开发者")
    private String bio;

    @Schema(description = "生日", example = "2000-01-01")
    private LocalDate birthday;

    @Schema(description = "QQ号", example = "123456789")
    private String qq;

    @Schema(description = "微信号", example = "wechat123")
    private String wechat;

    // ==================== 权限标识 ====================
    
    @Schema(description = "是否为档长（0-否，1-是）", example = "0", allowableValues = {"0", "1"})
    private Integer isClassLeader;
}