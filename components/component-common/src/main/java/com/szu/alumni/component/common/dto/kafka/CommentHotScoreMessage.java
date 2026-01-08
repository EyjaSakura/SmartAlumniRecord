package com.szu.alumni.component.common.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/8 17:16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentHotScoreMessage {

    /**
     * 评论ID
     */
    private Long commentId;

    /**
     * 热度得分
     */
    private Double hotScore;

    /**
     * 消息ID（用于同步标记）
     */
    private String messageId;
}
