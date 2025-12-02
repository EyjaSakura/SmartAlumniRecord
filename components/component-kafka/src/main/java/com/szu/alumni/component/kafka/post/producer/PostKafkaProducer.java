package com.szu.alumni.component.kafka.post.producer;

import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.kafka.PostLikeMessage;
import com.szu.alumni.component.common.dto.kafka.PostViewMessage;
import com.szu.alumni.component.common.enums.PostActionEnum;
import com.szu.alumni.component.kafka.constant.KafkaConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * 帖子 Kafka 消息生产者
 * 负责发送点赞和浏览相关的 Kafka 消息
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostKafkaProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RedisClient redisClient;

    @Value("${post.kafka.topic.like}")
    private String likeTopic;

    @Value("${post.kafka.topic.view}")
    private String viewTopic;

    /**
     * 发送点赞消息
     *
     * @param postId 帖子ID
     * @param userId 用户ID
     * @param action 操作类型 (LIKE/UNLIKE)
     */
    public void sendLikeMessage(Long postId, Long userId, PostActionEnum action) {
        String messageId = null;
        try {
            // 构建消息
            messageId = UUID.randomUUID().toString();
            PostLikeMessage message = PostLikeMessage.builder()
                    .postId(postId)
                    .userId(userId)
                    .action(action)
                    .operateTime(LocalDateTime.now())
                    .messageId(messageId)
                    .build();

            // 添加 Redis 标签 (待同步标记) - 使用 messageId 作为唯一标识
            redisClient.sset(KafkaConstants.KAFKA_PENDING_SYNC_LIKE, Collections.singletonList(messageId));

            // 异步发送消息 (按 postId 分区)
            CompletableFuture<SendResult<String, Object>> future = 
                    kafkaTemplate.send(likeTopic, postId.toString(), message);

            // 异步回调处理
            String finalMessageId = messageId;
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("点赞消息发送成功: postId={}, userId={}, action={}, messageId={}, partition={}", 
                            postId, userId, action, finalMessageId, result.getRecordMetadata().partition());
                } else {
                    log.error("点赞消息发送失败: postId={}, userId={}, messageId={}", postId, userId, finalMessageId, ex);
                    // 发送失败，移除标签
                    redisClient.srem(KafkaConstants.KAFKA_PENDING_SYNC_LIKE, finalMessageId);
                }
            });

        } catch (Exception e) {
            log.error("发送点赞消息异常: postId={}, userId={}, messageId={}", postId, userId, messageId, e);
            // 异常时也要移除标签
            if (messageId != null) {
                redisClient.srem(KafkaConstants.KAFKA_PENDING_SYNC_LIKE, messageId);
            }
        }
    }

    /**
     * 发送浏览消息
     *
     * @param postId 帖子ID
     * @param userId 用户ID (可选)
     */
    public void sendViewMessage(Long postId, Long userId) {
        String messageId = null;
        try {
            messageId = UUID.randomUUID().toString();
            PostViewMessage message = PostViewMessage.builder()
                    .postId(postId)
                    .userId(userId)
                    .increment(1)
                    .operateTime(LocalDateTime.now())
                    .messageId(messageId)
                    .build();

            // 添加 Redis 标签 - 使用 messageId 作为唯一标识
            redisClient.sset(KafkaConstants.KAFKA_PENDING_SYNC_VIEW, Collections.singletonList(messageId));

            // 发送消息
            CompletableFuture<SendResult<String, Object>> future = 
                    kafkaTemplate.send(viewTopic, postId.toString(), message);

            String finalMessageId = messageId;
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.debug("浏览消息发送成功: postId={}, messageId={}", postId, finalMessageId);
                } else {
                    log.error("浏览消息发送失败: postId={}, messageId={}", postId, finalMessageId, ex);
                    redisClient.srem(KafkaConstants.KAFKA_PENDING_SYNC_VIEW, finalMessageId);
                }
            });

        } catch (Exception e) {
            log.error("发送浏览消息异常: postId={}, messageId={}", postId, messageId, e);
            // 异常时也要移除标签
            if (messageId != null) {
                redisClient.srem(KafkaConstants.KAFKA_PENDING_SYNC_VIEW, messageId);
            }
        }
    }
}

