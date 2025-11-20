package com.szu.alumni.component.common.dto.community.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/11 13:12
 */
@Data
public class CollegePagesRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "当前页码", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer current;

    @Schema(description = "每页大小", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    private Integer size;

    @Schema(description = "学院编码（唯一）", example = "CS", requiredMode = Schema.RequiredMode.REQUIRED)
    private String collegeCode;

    @Schema(description = "学院名称", example = "计算机学院", requiredMode = Schema.RequiredMode.REQUIRED)
    private String collegeName;

    @Schema(description = "院长姓名", example = "张教授")
    private String dean;

    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;
}
