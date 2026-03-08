package com.szu.alumni.component.kafka.post.consumer;

import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.kafka.CommentHotScoreMessage;
import com.szu.alumni.component.kafka.constant.KafkaConstants;
import com.szu.alumni.component.repository.dao.post.PostCommentDao;
import com.szu.alumni.framework.kafka.core.BatchConsumerQueueManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/8 17:22
 */
/**
 * 评论热度分 Kafka 消费者
 * 负责消费评论热度分相关的 Kafka 消息并同步到数据库
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CommentHotScoreKafkaConsumer {

    private final PostCommentDao postCommentDao;
    private final RedisClient redisClient;

    @Value("${comment.batch.queue-capacity:10000}")
    private int queueCapacity;

    @Value("${comment.batch.batch-size:100}")
    private int batchSize;

    @Value("${comment.batch.schedule-interval:1}")
    private int scheduleInterval;

    private BatchConsumerQueueManager<CommentHotScoreMessage> queueManager;

    @PostConstruct
    public void init() {
        // 创建独立的队列管理器实例
        queueManager = new BatchConsumerQueueManager<CommentHotScoreMessage>(
                queueCapacity, batchSize, scheduleInterval, "CommentHotScore");
        queueManager.init();

        // 设置批量消费回调
        queueManager.setCallback(this::batchConsume);

        log.info("CommentHotScoreKafkaConsumer 初始化完成");
    }

    @PreDestroy
    public void destroy() {
        if (queueManager != null) {
            queueManager.destroy();
        }
        log.info("CommentHotScoreKafkaConsumer 已销毁");
    }

    @KafkaListener(
            topics = "${comment.kafka.topic.comment-hot-score}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(List<CommentHotScoreMessage> messages, Acknowledgment ack) {
        try {
            log.info("收到评论热度分消息批次: size={}", messages.size());

            boolean success = queueManager.offerAll(messages);

            if (success) {
                ack.acknowledge();
            }

        } catch (Exception e) {
            log.error("消费评论热度分消息异常", e);
        }
    }

    /**
     * 批量消费评论热度分消息
     * 对于同一个评论，取热度分最高的一条消息的热度值
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchConsume(List<CommentHotScoreMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }

        log.info("开始批量处理评论热度分消息: size={}", messages.size());

        // 按 commentId 分组，取每个评论的最高热度分
        Map<Long, CommentHotScoreMessage> maxHotScoreMap = messages.stream()
                .collect(Collectors.groupingBy(
                        CommentHotScoreMessage::getCommentId,
                        Collectors.collectingAndThen(
                                Collectors.maxBy(
                                        java.util.Comparator.comparing(CommentHotScoreMessage::getHotScore)
                                ),
                                optional -> optional.orElse(null)
                        )
                ));

        // 批量更新数据库
        for (Map.Entry<Long, CommentHotScoreMessage> entry : maxHotScoreMap.entrySet()) {
            Long commentId = entry.getKey();
            CommentHotScoreMessage message = entry.getValue();

            if (message != null) {
                try {
                    // 更新到 MySQL
                    postCommentDao.updateHotScore(commentId, message.getHotScore());
                    log.debug("更新评论热度分: commentId={}, hotScore={}", commentId, message.getHotScore());
                } catch (Exception e) {
                    log.error("更新评论热度分失败: commentId={}, hotScore={}",
                            commentId, message.getHotScore(), e);
                }
            }
        }

        // 批量删除同步标签 (使用 messageId)
        removeSyncTags(messages);

        log.info("批量处理评论热度分消息完成: 更新 {} 个评论", maxHotScoreMap.size());
    }

    /**
     * 删除 Redis 同步标签 (使用 messageId)
     */
    private void removeSyncTags(List<CommentHotScoreMessage> messages) {
        // 提取所有 messageId
        String[] messageIds = messages.stream()
                .map(CommentHotScoreMessage::getMessageId)
                .filter(Objects::nonNull)
                .toArray(String[]::new);

        if (messageIds.length > 0) {
            // 批量删除标签
            redisClient.srem(KafkaConstants.KAFKA_PENDING_SYNC_COMMENT_HOT_SCORE, messageIds);
            log.debug("删除评论热度分同步标签: size={}", messageIds.length);
        }
    }
}
