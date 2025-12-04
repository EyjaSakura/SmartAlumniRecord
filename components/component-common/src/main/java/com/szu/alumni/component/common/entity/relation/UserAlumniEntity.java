package com.szu.alumni.component.common.entity.relation;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/3 18:59
 */

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_user_alumni")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户校友信息关联实体")
public class UserAlumniEntity extends BaseEntity {

    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "校友ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long alumniId;
}
