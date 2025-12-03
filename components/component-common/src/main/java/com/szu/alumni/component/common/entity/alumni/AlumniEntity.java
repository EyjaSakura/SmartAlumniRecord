package com.szu.alumni.component.common.entity.alumni;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serial;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_alumni")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "校友档案实体")
public class AlumniEntity extends BaseEntity {
    
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "姓名", example = "张三", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "学号", example = "2020001001")
    private String number;

    @Schema(description = "身份 1 学生 2 教师 3 校友", example = "1", allowableValues = {"1", "2", "3"})
    private Integer identity;

    @Schema(description = "入学年份", example = "2020")
    private Integer grade;

    @Schema(description = "本校学历 0 - 无 1 - 本科 2 - 硕士 3 - 博士", example = "1", allowableValues = {"1", "2", "3", "0"})
    private Integer alumniType;

    @Schema(description = "学院", example = "1")
    private Long collegeId;

    @Schema(description = "班级", example = "1")
    private Long classId;

    @Schema(description = "专业", example = "计算机科学与技术")
    private String major;

    @Schema(description = "是否认证 0 认证 1 未认证", example = "1", allowableValues = {"1", "0"})
    private Integer status;
}
