package com.szu.alumni.component.kafka.post.consumer;

import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.kafka.PostViewMessage;
import com.szu.alumni.component.kafka.constant.KafkaConstants;
import com.szu.alumni.component.repository.dao.post.PostDao;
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
 * 帖子浏览 Kafka 消费者
 * 负责消费浏览相关的 Kafka 消息并同步到数据库
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PostViewKafkaConsumer {

    private final PostDao postDao;
    private final RedisClient redisClient;

    @Value("${post.batch.queue-capacity:10000}")
    private int queueCapacity;

    @Value("${post.batch.batch-size:500}")
    private int batchSize;

    @Value("${post.batch.schedule-interval:5}")
    private int scheduleInterval;

    private BatchConsumerQueueManager<PostViewMessage> queueManager;

    @PostConstruct
    public void init() {
        // 创建独立的队列管理器实例
        queueManager = new BatchConsumerQueueManager<PostViewMessage>(
                queueCapacity, batchSize, scheduleInterval, "PostView");
        queueManager.init();
        
        // 设置批量消费回调
        queueManager.setCallback(this::batchConsume);
        
        log.info("PostViewKafkaConsumer 初始化完成");
    }

    @PreDestroy
    public void destroy() {
        if (queueManager != null) {
            queueManager.destroy();
        }
        log.info("PostViewKafkaConsumer 已销毁");
    }

    @KafkaListener(
            topics = "${post.kafka.topic.view}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(List<PostViewMessage> messages, Acknowledgment ack) {
        try {
            log.info("收到浏览消息批次: size={}", messages.size());

            boolean success = queueManager.offerAll(messages);

            if (success) {
                ack.acknowledge();
            }

        } catch (Exception e) {
            log.error("消费浏览消息异常", e);
        }
    }

    /**
     * 批量消费浏览消息
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchConsume(List<PostViewMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }

        log.info("开始批量处理浏览消息: size={}", messages.size());

        // 1. 按 postId 聚合浏览量
        Map<Long, Integer> viewCountMap = messages.stream()
                .collect(Collectors.groupingBy(
                        PostViewMessage::getPostId,
                        Collectors.summingInt(PostViewMessage::getIncrement)
                ));

        // 2. 批量更新数据库
        for (Map.Entry<Long, Integer> entry : viewCountMap.entrySet()) {
            Long postId = entry.getKey();

            try {
                // 从 Redis 获取最新浏览量
                String viewKey = CacheConstants.getPostViewCountKey(postId);
                String viewCountStr = redisClient.get(viewKey, String.class);

                if (viewCountStr != null) {
                    Integer totalViewCount = Integer.parseInt(viewCountStr);
                    // 更新到 MySQL
                    postDao.updateViewCount(postId, totalViewCount);
                    log.debug("更新浏览量: postId={}, count={}", postId, totalViewCount);
                }

            } catch (Exception e) {
                log.error("更新浏览量失败: postId={}", postId, e);
            }
        }

        // 3. 批量删除同步标签 (使用 messageId)
        removeSyncTags(messages);

        log.info("批量处理浏览消息完成: 更新 {} 个帖子", viewCountMap.size());
    }

    /**
     * 删除 Redis 同步标签 (使用 messageId)
     */
    private void removeSyncTags(List<PostViewMessage> messages) {
        // 提取所有 messageId
        String[] messageIds = messages.stream()
                .map(PostViewMessage::getMessageId)
                .filter(Objects::nonNull)
                .toArray(String[]::new);

        if (messageIds.length > 0) {
            // 批量删除标签
            redisClient.srem(KafkaConstants.KAFKA_PENDING_SYNC_VIEW, messageIds);
            log.debug("删除浏览同步标签: size={}", messageIds.length);
        }
    }
}

