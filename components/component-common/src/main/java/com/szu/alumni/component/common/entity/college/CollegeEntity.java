package com.szu.alumni.component.common.entity.college;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 学院实体类
 * 对应数据库表：tb_college
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_college")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "学院实体")
public class CollegeEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "学院编码（唯一）", example = "CS", requiredMode = Schema.RequiredMode.REQUIRED)
    private String collegeCode;

    @Schema(description = "学院名称", example = "计算机学院", requiredMode = Schema.RequiredMode.REQUIRED)
    private String collegeName;

    @Schema(description = "学院简介", example = "计算机学院成立于...")
    private String description;

    @Schema(description = "学院Logo", example = "https://example.com/logo.jpg")
    private String logo;

    @Schema(description = "院长姓名", example = "张教授")
    private String dean;

    @Schema(description = "联系电话", example = "0755-12345678")
    private String contactPhone;

    @Schema(description = "联系邮箱", example = "cs@university.edu.cn")
    private String email;

    @Schema(description = "学院地址", example = "教学楼A座")
    private String address;

    @Schema(description = "排序顺序", example = "1")
    private Integer sortOrder;

    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;
}

