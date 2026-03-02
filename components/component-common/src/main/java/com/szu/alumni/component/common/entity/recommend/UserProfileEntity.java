package com.szu.alumni.component.common.entity.recommend;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 用户画像实体类
 * 存储用户的兴趣偏好和行为特征
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName(value = "tb_user_profile", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户画像实体")
public class UserProfileEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "标签偏好 {\"篮球\": 0.8, \"编程\": 0.6}", example = "{\"篮球\": 0.8}")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Double> tagPreferences;

    @Schema(description = "帖子类型偏好 {\"NORMAL\": 0.7, \"MARKET\": 0.3}", example = "{\"NORMAL\": 0.7}")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Double> postTypePreferences;

    @Schema(description = "RedisStack中的用户兴趣向量key", example = "user:vector:1")
    private String interestVectorKey;

    @Schema(description = "活跃天数统计", example = "30")
    @Builder.Default
    private Integer activeDays = 0;

    @Schema(description = "最后活跃时间", example = "2024-01-01 12:00:00")
    private LocalDateTime lastActiveTime;
}
