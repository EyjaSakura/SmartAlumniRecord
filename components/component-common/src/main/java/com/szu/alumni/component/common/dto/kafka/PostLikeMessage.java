package com.szu.alumni.component.common.dto.kafka;

import com.szu.alumni.component.common.enums.PostActionEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 帖子点赞消息
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostLikeMessage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 帖子ID
     */
    private Long postId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 操作类型: LIKE-点赞, UNLIKE-取消点赞
     */
    private PostActionEnum action;

    /**
     * 操作时间
     */
    private LocalDateTime operateTime;

    /**
     * 消息ID (幂等性保证)
     */
    private String messageId;
}

