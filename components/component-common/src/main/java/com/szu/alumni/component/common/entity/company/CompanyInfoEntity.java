package com.szu.alumni.component.common.entity.company;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/20 17:01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_company_info")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "企业名称模糊搜索实体")
public class CompanyInfoEntity extends BaseEntity {

    @Schema(description = "企业名称")
    private String name;

    @Schema(description = "企业名称拼音")
    private String namePy;
}
