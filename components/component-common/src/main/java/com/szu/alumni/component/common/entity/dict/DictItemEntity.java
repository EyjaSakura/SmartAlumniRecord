package com.szu.alumni.component.common.entity.dict;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/25 12:10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@TableName("tb_dict_item")
@Accessors(chain = true)
@Schema(description = "字典项实体")
public class DictItemEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "字典ID")
    private Long dictId;

    @Schema(description = "字典项值")
    private String itemValue;

    @Schema(description = "字典项名称")
    private String label;

    @Schema(description = "字典类型")
    private String dictType;

    @Schema(description = "字典项描述")
    private String description;

    @Schema(description = "排序（升序）")
    private Integer sortOrder;
}
