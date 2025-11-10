package com.szu.alumni.component.common.entity.relation;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户关注实体类
 * 对应数据库表：tb_user_follow
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_user_follow")
@Schema(description = "用户关注实体")
public class UserFollowEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID", example = "1")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "关注者用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long followerId;

    @Schema(description = "被关注者用户ID", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long followeeId;

    @Schema(description = "备注", example = "我的好友")
    private String remark;

    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;
}

