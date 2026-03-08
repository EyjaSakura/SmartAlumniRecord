package com.szu.alumni.component.kafka.post.consumer;

import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.kafka.CommentReplyCountMessage;
import com.szu.alumni.component.kafka.constant.KafkaConstants;
import com.szu.alumni.component.repository.dao.post.PostCommentDao;
import com.szu.alumni.framework.kafka.core.BatchConsumerQueueManager;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/8 16:49
 */

/**
 * 评论回复数 Kafka 消费者
 * 负责消费评论回复数相关的 Kafka 消息并同步到数据库
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CommentReplyCountKafkaConsumer {

    private final PostCommentDao postCommentDao;
    private final RedisClient redisClient;

    @Value("${comment.batch.queue-capacity:10000}")
    private int queueCapacity;

    @Value("${comment.batch.batch-size:100}")
    private int batchSize;

    @Value("${comment.batch.schedule-interval:1}")
    private int scheduleInterval;

    private BatchConsumerQueueManager<CommentReplyCountMessage> queueManager;

    @PostConstruct
    public void init() {
        // 创建独立的队列管理器实例
        queueManager = new BatchConsumerQueueManager<CommentReplyCountMessage>(
                queueCapacity, batchSize, scheduleInterval, "CommentReplyCount");
        queueManager.init();

        // 设置批量消费回调
        queueManager.setCallback(this::batchConsume);

        log.info("CommentReplyCountKafkaConsumer 初始化完成");
    }

    @PreDestroy
    public void destroy() {
        if (queueManager != null) {
            queueManager.destroy();
        }
        log.info("CommentReplyCountKafkaConsumer 已销毁");
    }

    @KafkaListener(
            topics = "${comment.kafka.topic.comment-reply}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(List<CommentReplyCountMessage> messages, Acknowledgment ack) {
        try {
            log.info("收到评论回复数消息批次: size={}", messages.size());

            boolean success = queueManager.offerAll(messages);

            if (success) {
                ack.acknowledge();
            }

        } catch (Exception e) {
            log.error("消费评论回复数消息异常", e);
        }
    }

    /**
     * 批量消费评论回复数消息
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchConsume(List<CommentReplyCountMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }

        log.info("开始批量处理评论回复数消息: size={}", messages.size());

        // 1. 按 commentId 聚合回复数变化量
        Map<Long, Integer> replyCountChangeMap = messages.stream()
                .collect(Collectors.groupingBy(
                        CommentReplyCountMessage::getCommentId,
                        Collectors.summingInt(CommentReplyCountMessage::getCount)
                ));

        // 2. 批量更新数据库
        for (Map.Entry<Long, Integer> entry : replyCountChangeMap.entrySet()) {
            Long commentId = entry.getKey();
            Integer increment = entry.getValue();

            try {
                // 更新到 MySQL
                postCommentDao.updateReplyCount(commentId, increment);
                log.debug("增加评论回复数: commentId={}, increment={}", commentId, increment);

            } catch (Exception e) {
                log.error("更增加评论回复数失败: commentId={}, increment={}", commentId, increment, e);
            }
        }

        // 3. 批量删除同步标签 (使用 messageId)
        removeSyncTags(messages);

        log.info("批量处理评论回复数消息完成: 更新 {} 个评论", replyCountChangeMap.size());
    }

    /**
     * 删除 Redis 同步标签 (使用 messageId)
     */
    private void removeSyncTags(List<CommentReplyCountMessage> messages) {
        // 提取所有 messageId
        String[] messageIds = messages.stream()
                .map(CommentReplyCountMessage::getMessageId)
                .filter(Objects::nonNull)
                .toArray(String[]::new);

        if (messageIds.length > 0) {
            // 批量删除标签
            redisClient.srem(KafkaConstants.KAFKA_PENDING_SYNC_REPLY_COUNT, messageIds);
            log.debug("删除评论回复数同步标签: size={}", messageIds.length);
        }
    }
}
