package com.szu.alumni.component.common.dto.company.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/20 17:47
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateCompanyInfoRequest {

    @Schema(description = "公司名称", example = "腾讯")
    private String name;
}
