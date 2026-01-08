package com.szu.alumni.component.kafka.constant;

/**
 * Kafka 常量
 * 
 * @author SmartAlumniRecord
 */
public class KafkaConstants {

    /**
     * Kafka消息待同步标记前缀
     */
    public static final String KAFKA_PENDING_SYNC_PREFIX = "alumni:kafka:pending:sync:";

    /**
     * 待同步点赞标记集合（Set类型）
     */
    public static final String KAFKA_PENDING_SYNC_LIKE = KAFKA_PENDING_SYNC_PREFIX + "like";

    /**
     * 待同步浏览标记集合（Set类型）
     */
    public static final String KAFKA_PENDING_SYNC_VIEW = KAFKA_PENDING_SYNC_PREFIX + "view";

    /**
     * 待同步评论回复数标记集合（Set类型）
     */
    public static final String KAFKA_PENDING_SYNC_REPLY_COUNT = KAFKA_PENDING_SYNC_PREFIX + "comment-reply";

    /**
     * 待同步评论热度分计算标记集合（Set类型）
     */
    public static final String KAFKA_PENDING_SYNC_COMMENT_HOT_SCORE = KAFKA_PENDING_SYNC_PREFIX + "comment-hot-score";

}

