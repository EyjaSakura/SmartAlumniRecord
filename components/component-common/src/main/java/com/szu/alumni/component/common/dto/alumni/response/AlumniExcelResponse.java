package com.szu.alumni.component.common.dto.alumni.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/2 14:15
 */
@Data
@Builder
public class AlumniExcelResponse {

    @Schema(description = "有无错误 true-有错误 false-全部成功")
    private Boolean hasError;

    @Schema(description = "错误行")
    private List<Integer> errorLine;

    @Schema(description = "错误信息")
    private List<String> errorMessages;
}
