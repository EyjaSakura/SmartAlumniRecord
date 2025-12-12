package com.szu.alumni.component.common.dto.alumni.request;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.szu.alumni.framework.excel.annotation.DictTypeProperty;
import com.szu.alumni.framework.excel.annotation.ExcelLine;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "校友Excel导入VO")
public class AlumniExcelRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelIgnore
    @ExcelLine
    @Schema(description = "行号")
    private Integer lineNumber;

    @ExcelProperty("姓名")
    @Schema(description = "姓名")
    private String name;

    @ExcelProperty("学号")
    @Schema(description = "学号")
    private String number;

    @ExcelProperty("身份")
    @Schema(description = "身份", example = "学生 ,教师 , 校友")
    @DictTypeProperty("identity")
    private String identity;

    @ExcelProperty("本校学历")
    @Schema(description = "本校学历 0 - 未知 1 - 本科 2 - 硕士 3 - 博士", example = "1", allowableValues = {"1", "2", "3", "0"})
    @DictTypeProperty("alumni_type")
    private String alumniType;

    @ExcelProperty("年份")
    @Schema(description = "年份")
    private Integer grade;

    @ExcelProperty("学院")
    @Schema(description = "学院")
    private String collegeName;

    @ExcelProperty("专业")
    @Schema(description = "专业")
    private String major;

    @ExcelProperty("班级")
    @Schema(description = "班级")
    private String className;
}
