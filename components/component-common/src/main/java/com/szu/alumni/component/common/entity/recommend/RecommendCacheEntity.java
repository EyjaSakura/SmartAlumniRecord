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
import java.util.List;
import java.util.Map;

/**
 * 推荐缓存实体类
 * 缓存用户的推荐结果，避免频繁计算
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName(value = "tb_recommend_cache", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
@Schema(description = "推荐缓存实体")
public class RecommendCacheEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "推荐类型", example = "POST", 
            allowableValues = {"POST", "FRIEND"})
    private String recommendType;

    @Schema(description = "推荐项ID列表", example = "[1001, 1002, 1003]")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Long> itemIds;

    @Schema(description = "召回信息 (各路召回占比、得分等)", example = "{\"vector\": 0.4, \"friend\": 0.3}")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> recallInfo;

    @Schema(description = "过期时间", example = "2024-01-01 13:00:00")
    private LocalDateTime expireTime;

    /**
     * 推荐类型常量
     */
    public interface RecommendType {
        /** 帖子推荐 */
        String POST = "POST";
        /** 好友推荐 */
        String FRIEND = "FRIEND";
    }

    /**
     * 判断缓存是否过期
     */
    public boolean isExpired() {
        return expireTime != null && LocalDateTime.now().isAfter(expireTime);
    }
}
