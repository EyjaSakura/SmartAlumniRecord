package com.szu.alumni.component.kafka.post.producer;



import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.kafka.CommentHotScoreMessage;
import com.szu.alumni.component.common.dto.kafka.CommentReplyCountMessage;
import com.szu.alumni.component.kafka.constant.KafkaConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/8 16:46
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentKafkaProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final RedisClient redisClient;

    @Value("${post.kafka.topic.comment-reply}")
    private String commentReplyTopic;

    @Value("${post.kafka.topic.comment-hot-score}")
    private String hotScoreTopic;

    /**
     * 发送评论回复数增加消息
     *
     * @param commentId 评论ID
     * @param increment 增加的数量（可为负数，表示减少）
     */
    public void sendCommentReplyCountMessage(Long commentId, Integer increment) {
        String messageId = null;
        try {
            // 构建消息
            messageId = UUID.randomUUID().toString();
            CommentReplyCountMessage message = CommentReplyCountMessage.builder()
                    .commentId(commentId)
                    .count(increment)
                    .messageId(messageId)
                    .build();

            // 添加 Redis 标签 (待同步标记) - 使用 messageId 作为唯一标识
            redisClient.sset(KafkaConstants.KAFKA_PENDING_SYNC_REPLY_COUNT,
                    Collections.singletonList(messageId));

            // 异步发送消息 (按 commentId 分区)
            CompletableFuture<SendResult<String, Object>> future =
                    kafkaTemplate.send(commentReplyTopic, commentId.toString(), message);

            // 异步回调处理
            String finalMessageId = messageId;
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("评论回复数消息发送成功: commentId={}, increment={}, messageId={}, partition={}",
                            commentId, increment, finalMessageId, result.getRecordMetadata().partition());
                } else {
                    log.error("评论回复数消息发送失败: commentId={}, increment={}, messageId={}",
                            commentId, increment, finalMessageId, ex);
                    // 发送失败，移除标签
                    redisClient.srem(KafkaConstants.KAFKA_PENDING_SYNC_REPLY_COUNT, finalMessageId);
                }
            });

        } catch (Exception e) {
            log.error("发送评论回复数消息异常: commentId={}, increment={}, messageId={}",
                    commentId, increment, messageId, e);
            // 异常时也要移除标签
            if (messageId != null) {
                redisClient.srem(KafkaConstants.KAFKA_PENDING_SYNC_REPLY_COUNT, messageId);
            }
        }
    }

    /**
     * 发送评论热度分更新消息
     *
     * @param commentId 评论ID
     * @param hotScore 热度分值
     */
    public void sendCommentHotScoreMessage(Long commentId, Double hotScore) {
        String messageId = null;
        try {
            // 构建消息
            messageId = UUID.randomUUID().toString();
            CommentHotScoreMessage message = CommentHotScoreMessage.builder()
                    .commentId(commentId)
                    .hotScore(hotScore)
                    .messageId(messageId)
                    .build();

            // 添加 Redis 标签 (待同步标记) - 使用 messageId 作为唯一标识
            redisClient.sset(KafkaConstants.KAFKA_PENDING_SYNC_COMMENT_HOT_SCORE,
                    Collections.singletonList(messageId));

            // 异步发送消息 (按 commentId 分区)
            CompletableFuture<SendResult<String, Object>> future =
                    kafkaTemplate.send(hotScoreTopic, commentId.toString(), message);

            // 异步回调处理
            String finalMessageId = messageId;
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("评论热度分消息发送成功: commentId={}, hotScore={}, messageId={}, partition={}",
                            commentId, hotScore, finalMessageId, result.getRecordMetadata().partition());
                } else {
                    log.error("评论热度分消息发送失败: commentId={}, hotScore={}, messageId={}",
                            commentId, hotScore, finalMessageId, ex);
                    // 发送失败，移除标签
                    redisClient.srem(KafkaConstants.KAFKA_PENDING_SYNC_COMMENT_HOT_SCORE, finalMessageId);
                }
            });

        } catch (Exception e) {
            log.error("发送评论热度分消息异常: commentId={}, hotScore={}, messageId={}",
                    commentId, hotScore, messageId, e);
            // 异常时也要移除标签
            if (messageId != null) {
                redisClient.srem(KafkaConstants.KAFKA_PENDING_SYNC_COMMENT_HOT_SCORE, messageId);
            }
        }
    }
}
