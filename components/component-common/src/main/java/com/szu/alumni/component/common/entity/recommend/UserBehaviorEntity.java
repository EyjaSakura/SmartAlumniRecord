package com.szu.alumni.component.common.entity.recommend;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 用户行为记录实体类
 * 记录用户的所有行为轨迹，用于构建用户画像和推荐模型
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "tb_user_behavior", autoResultMap = true)
@Schema(description = "用户行为记录实体")
public class UserBehaviorEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID", example = "1")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "行为类型", example = "VIEW", 
            allowableValues = {"VIEW", "LIKE", "UNLIKE", "COMMENT", "SHARE", "PUBLISH"})
    private String actionType;

    @Schema(description = "目标ID (帖子ID/评论ID等)", example = "1001")
    private Long targetId;

    @Schema(description = "目标类型", example = "POST", 
            allowableValues = {"POST", "COMMENT", "USER"})
    @Builder.Default
    private String targetType = "POST";

    @Schema(description = "扩展信息 (如停留时长、来源页面等)", example = "{\"duration\": 30}")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> extraInfo;

    @Schema(description = "行为发生时间", example = "2024-01-01 12:00:00")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 行为类型枚举
     */
    public interface ActionType {
        /** 浏览 */
        String VIEW = "VIEW";
        /** 点赞 */
        String LIKE = "LIKE";
        /** 取消点赞 */
        String UNLIKE = "UNLIKE";
        /** 评论 */
        String COMMENT = "COMMENT";
        /** 分享 */
        String SHARE = "SHARE";
        /** 发布 */
        String PUBLISH = "PUBLISH";
    }

    /**
     * 目标类型枚举
     */
    public interface TargetType {
        /** 帖子 */
        String POST = "POST";
        /** 评论 */
        String COMMENT = "COMMENT";
        /** 用户 */
        String USER = "USER";
    }

    /**
     * 创建行为记录
     */
    public static UserBehaviorEntity of(Long userId, String actionType, Long targetId) {
        return UserBehaviorEntity.builder()
                .userId(userId)
                .actionType(actionType)
                .targetId(targetId)
                .targetType(TargetType.POST)
                .build();
    }

    /**
     * 创建行为记录（带目标类型）
     */
    public static UserBehaviorEntity of(Long userId, String actionType, Long targetId, String targetType) {
        return UserBehaviorEntity.builder()
                .userId(userId)
                .actionType(actionType)
                .targetId(targetId)
                .targetType(targetType)
                .build();
    }
}
