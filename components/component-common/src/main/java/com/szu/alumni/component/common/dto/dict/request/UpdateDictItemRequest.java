package com.szu.alumni.component.common.dto.dict.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/25 14:59
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateDictItemRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID", example = "1")
    @NotNull(message = "主键ID不能为空")
    private Long id;

    @Schema(description = "字典项值")
    @NotBlank(message = "字典项值不能为空")
    private String itemValue;

    @Schema(description = "字典项名称")
    @NotBlank(message = "字典项名称不能为空")
    private String label;

    @Schema(description = "字典项描述")
    private String description;

    @Schema(description = "排序（升序）")
    private Integer sortOrder;

}
