package com.szu.alumni.component.common.dto.alumni.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 11:27
 */
@Data
public class AlumniPageRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "当前页码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long current;

    @Schema(description = "每页大小", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    private Long size;

    @Schema(description = "身份 1 学生 2 教师 3 校友", example = "1", allowableValues = {"1", "2", "3"})
    private Integer identity;

    @Schema(description = "入学年份", example = "2020")
    private Integer grade;

    @Schema(description = "学院", example = "1")
    private Long collegeId;

    @Schema(description = "班级", example = "1")
    private Long classId;

    @Schema(description = "专业", example = "计算机科学与技术")
    private String major;

    @Schema(description = "姓名 模糊匹配", example = "张三")
    private String name;

    @Schema(description = "学号 后模糊匹配", example = "2020001001")
    private String number;

    @Schema(description = "是否认证 0 未认证 1 已认证", example = "1", allowableValues = {"1", "0"})
    private Integer status;


}
