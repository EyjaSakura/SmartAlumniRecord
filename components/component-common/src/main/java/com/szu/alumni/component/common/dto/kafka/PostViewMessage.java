package com.szu.alumni.component.common.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 帖子浏览消息
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostViewMessage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 帖子ID
     */
    private Long postId;

    /**
     * 用户ID (可选)
     */
    private Long userId;

    /**
     * 浏览量增量 (默认1)
     */
    private Integer increment;

    /**
     * 操作时间
     */
    private LocalDateTime operateTime;

    /**
     * 消息ID
     */
    private String messageId;
}

