package com.szu.alumni.component.common.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/8 16:38
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentReplyCountMessage {

    /**
     * 评论ID
     */
    private Long commentId;

    /**
     * 评论数量增减值
     */
    private Integer count;

    /**
     * 消息ID
     */
    private String messageId;


}
