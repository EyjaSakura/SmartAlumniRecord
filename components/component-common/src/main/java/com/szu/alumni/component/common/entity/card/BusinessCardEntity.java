package com.szu.alumni.component.common.entity.card;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 名片实体类
 * 对应数据库表：tb_business_card
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_business_card")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "名片实体")
public class BusinessCardEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "名片名称", example = "工作名片", requiredMode = Schema.RequiredMode.REQUIRED)
    private String cardName;

    @Schema(description = "真实姓名", example = "张三", requiredMode = Schema.RequiredMode.REQUIRED)
    private String realName;

    @Schema(description = "公司名称", example = "腾讯科技")
    private String company;

    @Schema(description = "职位", example = "高级Java工程师")
    private String jobTitle;

    @Schema(description = "电话", example = "13800138000")
    private String phone;

    @Schema(description = "邮箱", example = "zhangsan@example.com")
    private String email;

    @Schema(description = "微信号", example = "wechat123")
    private String wechat;

    @Schema(description = "QQ号", example = "123456789")
    private String qq;

    @Schema(description = "地址", example = "深圳市南山区科技园")
    private String address;

    @Schema(description = "网站", example = "https://www.example.com")
    private String website;

    @Schema(description = "头像", example = "https://example.com/avatar.jpg")
    private String avatar;

    @Schema(description = "二维码", example = "https://example.com/qr.jpg")
    private String qrCode;

    @Schema(description = "个人简介", example = "热爱编程的开发者")
    private String introduction;

    @Schema(description = "是否为默认名片（0-否，1-是）", example = "1", allowableValues = {"0", "1"})
    private Integer isDefault;

    @Schema(description = "是否公开（0-私密，1-公开）", example = "1", allowableValues = {"0", "1"})
    private Integer isPublic;

    @Schema(description = "分享次数", example = "10")
    private Integer shareCount;
}

