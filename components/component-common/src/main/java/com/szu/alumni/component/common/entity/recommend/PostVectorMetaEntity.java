package com.szu.alumni.component.common.entity.recommend;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 帖子向量元数据实体类
 * MySQL和RedisStack的桥接表，记录帖子向量信息
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_post_vector_meta")
@Schema(description = "帖子向量元数据实体")
public class PostVectorMetaEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "帖子ID（主键）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @TableId(value = "post_id", type = IdType.INPUT)
    private Long postId;

    @Schema(description = "RedisStack中的向量key", example = "post:vector:1")
    private String vectorKey;

    @Schema(description = "向量版本号", example = "1")
    @Builder.Default
    private Integer vectorVersion = 1;

    @Schema(description = "向量维度", example = "512")
    @Builder.Default
    private Integer vectorDim = 512;

    @Schema(description = "标签hash值（用于判断是否需要重新生成向量）", example = "a1b2c3d4")
    private String tagsHash;

    @Schema(description = "最后更新时间", example = "2024-01-01 12:00:00")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime lastUpdateTime;

    /**
     * 创建向量元数据
     */
    public static PostVectorMetaEntity of(Long postId) {
        return PostVectorMetaEntity.builder()
                .postId(postId)
                .vectorKey("post:vector:" + postId)
                .vectorVersion(1)
                .vectorDim(512)
                .build();
    }

    /**
     * 递增版本号
     */
    public void incrementVersion() {
        this.vectorVersion = (this.vectorVersion == null ? 1 : this.vectorVersion + 1);
    }
}
