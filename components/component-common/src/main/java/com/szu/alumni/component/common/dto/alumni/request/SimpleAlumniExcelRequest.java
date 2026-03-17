package com.szu.alumni.component.common.dto.alumni.request;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.szu.alumni.framework.excel.annotation.ExcelLine;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 简略版学生校友信息导入请求
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "简略版学生校友信息导入请求")
public class SimpleAlumniExcelRequest {

    @ExcelIgnore
    @ExcelLine
    @Schema(description = "行号")
    private Integer lineNumber;

    @Schema(description = "姓名", example = "张三", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("姓名")
    @NotBlank(message = "姓名不能为空")
    private String name;

    @Schema(description = "学号", example = "2020001001", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("学号")
    @NotBlank(message = "学号不能为空")
    private String number;

    @Schema(description = "专业", example = "计算机科学与技术")
    private String major;
}
