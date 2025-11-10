package com.szu.alumni.component.common.entity.company;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 企业实体类
 * 对应数据库表：tb_company
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_company")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "企业实体")
public class CompanyEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "企业名称", example = "腾讯科技有限公司", requiredMode = Schema.RequiredMode.REQUIRED)
    private String companyName;

    @Schema(description = "企业编码/统一社会信用代码", example = "91440300708461136T")
    private String companyCode;

    @Schema(description = "所属行业", example = "互联网")
    private String industry;

    @Schema(description = "企业类型", example = "有限责任公司")
    private String companyType;

    @Schema(description = "企业规模", example = "10000人以上")
    private String scale;

    @Schema(description = "成立日期", example = "1998-11-11")
    private LocalDate foundedDate;

    @Schema(description = "法人代表", example = "马化腾")
    private String legalPerson;

    @Schema(description = "注册资本", example = "1000万")
    private String registeredCapital;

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

    @Schema(description = "联系电话", example = "0755-12345678")
    private String contactPhone;

    @Schema(description = "企业邮箱", example = "contact@tencent.com")
    private String email;

    @Schema(description = "企业网站", example = "https://www.tencent.com")
    private String website;

    @Schema(description = "企业Logo", example = "https://example.com/logo.jpg")
    private String logo;

    @Schema(description = "企业简介", example = "腾讯以技术丰富互联网用户的生活...")
    private String description;

    @Schema(description = "经营范围", example = "互联网信息服务...")
    private String businessScope;

    @Schema(description = "主营业务", example = "社交、游戏、云服务...")
    private String mainProducts;

    @Schema(description = "创建人用户ID（校友）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long creatorUserId;

    @Schema(description = "浏览次数", example = "100")
    private Integer viewCount;

    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;
}

