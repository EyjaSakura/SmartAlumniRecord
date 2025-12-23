package com.szu.alumni.component.common.entity.post;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;

/**
 * 帖子审核实体类
 * 
 * <p>功能说明：
 * <ul>
 *   <li>记录帖子的每次审核操作</li>
 *   <li>支持机器审核和人工审核</li>
 *   <li>按时间顺序记录所有审核意见</li>
 * </ul>
 * 
 * @author SZU Alumni Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@TableName("tb_post_review")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "帖子审核实体")
public class PostReviewEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    // ===== 关联信息 =====

    @Schema(description = "帖子ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long postId;

    // ===== 操作人信息 =====

    @Schema(description = "操作人ID（0表示系统自动审核）", example = "1001")
    @Builder.Default
    private Long operatorId = 0L;

    @Schema(description = "操作人姓名", example = "张三")
    @Builder.Default
    private String operatorName = "系统";

    // ===== 审核意见 =====

    @Schema(description = "审核意见", example = "机器审核通过，内容正常", requiredMode = Schema.RequiredMode.REQUIRED)
    private String opinion;

    /**
     * 创建人工审核记录
     * 
     * @param postId 帖子ID
     * @param operatorId 操作人ID
     * @param opinion 审核意见
     * @return 审核实体
     */
    public static PostReviewEntity createReview(Long postId, Long operatorId, String opinion) {
        return PostReviewEntity.builder()
                .postId(postId)
                .operatorId(operatorId)
                .operatorName(operatorId.equals(0L) ? "机器" : "管理员")
                .opinion(opinion)
                .build();
    }
}

