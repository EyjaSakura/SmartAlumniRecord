package com.szu.alumni.component.common.entity.relation;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDate;

/**
 * 用户企业关联实体类
 * 对应数据库表：tb_user_company
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_user_company")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户企业关联实体")
public class UserCompanyEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "企业ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long companyId;

    @Schema(description = "关系类型（1-创始人，2-员工，3-投资人，4-合作伙伴）", example = "2", allowableValues = {"1", "2", "3", "4"})
    private Integer relationshipType;

    @Schema(description = "职位", example = "高级Java工程师")
    private String jobTitle;

    @Schema(description = "部门", example = "技术部")
    private String department;

    @Schema(description = "入职日期", example = "2020-01-01")
    private LocalDate joinDate;

    @Schema(description = "离职日期", example = "2023-12-31")
    private LocalDate leaveDate;

    @Schema(description = "是否在职（0-已离职，1-在职）", example = "1", allowableValues = {"0", "1"})
    private Integer isCurrent;

    @Schema(description = "关系描述", example = "在这里工作很开心")
    private String description;
}

