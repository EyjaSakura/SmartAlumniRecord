package com.szu.alumni.component.common.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.szu.alumni.framework.excel.annotation.ExcelLine;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 14:47
 */
@Data
public class AlumniExcelVO {

    /**
     * 行号
     */
    @ExcelIgnore
    @ExcelLine
    private Integer lineNumber;

    @ExcelProperty("姓名")
    private String name;

    @ExcelProperty("学号")
    private String number;

    @ExcelProperty("身份")
    private Integer identity;

    @ExcelProperty("年份")
    private Integer enrollmentYear;

    @ExcelProperty("学院")
    private String collegeName;

    @ExcelProperty("专业")
    private String major;

    @ExcelProperty("班级")
    private String className;
}
