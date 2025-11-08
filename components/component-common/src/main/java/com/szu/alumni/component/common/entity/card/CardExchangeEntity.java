package com.szu.alumni.component.common.entity.card;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 名片交换记录实体类
 * 对应数据库表：tb_card_exchange
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_card_exchange")
@Schema(description = "名片交换记录实体")
public class CardExchangeEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID", example = "1")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "发送方用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long senderId;

    @Schema(description = "接收方用户ID", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long receiverId;

    @Schema(description = "发送方名片ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long senderCardId;

    @Schema(description = "接收方名片ID（互换时填写）", example = "2")
    private Long receiverCardId;

    @Schema(description = "交换类型（1-单向分享，2-双向交换）", example = "1", allowableValues = {"1", "2"})
    private Integer exchangeType;

    @Schema(description = "状态（1-待接收，2-已接收，3-已拒绝）", example = "1", allowableValues = {"1", "2", "3"})
    private Integer status;

    @Schema(description = "附加消息", example = "很高兴认识你")
    private String message;

    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2024-01-01 12:00:00")
    private LocalDateTime updateTime;
}

