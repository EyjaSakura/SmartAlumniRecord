package com.szu.alumni.component.common.dto.clazz.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 10:57
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "班级查询请求 自由组合查询条件")
public class ClassQueryRequest {

    @Schema(description = "班级名称 模糊查询", example = "软件工程01b")
    private String className;

    @Schema(description = "班级类型", example = "1")
    private Integer classType;

    @Schema(description = "班级所属学院ID", example = "1")
    private Long collegeId;

    @Schema(description = "班级年级", example = "2025")
    private Integer grade;

    @Schema(description = "班级专业", example = "软件工程")
    private String major;
}
