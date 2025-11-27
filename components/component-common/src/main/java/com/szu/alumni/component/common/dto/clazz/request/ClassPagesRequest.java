package com.szu.alumni.component.common.dto.clazz.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 21:34
 */
@Data
public class ClassPagesRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "当前页码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer current;

    @Schema(description = "每页大小", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    private Integer size;

    @Schema(description = "年级", example = "2022")
    private Integer grade;

    @Schema(description = "所属学院ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long collegeId;

    @Schema(description = "班级名称", example = "计算机2020级1班", requiredMode = Schema.RequiredMode.REQUIRED)
    private String className;

    @Schema(description = "班级类型（1-本科，2-硕士，3-博士）", example = "1", allowableValues = {"1", "2", "3"})
    private Integer classType;

    @Schema(description = "专业", example = "计算机科学与技术")
    private String major;

    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;
}
