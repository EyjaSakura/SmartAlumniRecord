package com.szu.alumni.component.common.dto.alumni.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 11:06
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateAlumniRequest {

    @Schema(description = "姓名", example = "张三", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank
    private String name;

    @Schema(description = "学号", example = "2020001001")
    @NotBlank
    private String number;

    @Schema(description = "身份 1 学生 2 教师 3 校友", example = "1", allowableValues = {"1", "2", "3"})
    @NotNull
    private Integer identity;

    @Schema(description = "入学年份", example = "2020")
    @NotNull
    private Integer grade;

    @Schema(description = "本校学历 0 - 未知 1 - 本科 2 - 硕士 3 - 博士", example = "1", allowableValues = {"1", "2", "3", "0"})
    @NotNull
    private Integer alumniType;

    @Schema(description = "学院", example = "1")
    @NotNull
    private Long collegeId;

    @Schema(description = "班级", example = "1 学生必填")
    private Long classId;

    @Schema(description = "专业", example = "计算机科学与技术")
    private String major;
}
