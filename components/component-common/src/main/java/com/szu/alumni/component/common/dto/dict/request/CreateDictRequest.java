package com.szu.alumni.component.common.dto.dict.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/25 14:39
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateDictRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "字典类型 对应数据库字段")
    @NotBlank(message = "字典类型不能为空")
    private String dictType;

    @Schema(description = "字典名称描述")
    @NotBlank(message = "字典名称不能为空")
    private String description;

    @Schema(description = "备注信息")
    private String remarks;
}
