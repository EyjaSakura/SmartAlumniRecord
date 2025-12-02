package com.szu.alumni.component.kafka.post.consumer;

import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.kafka.PostLikeMessage;
import com.szu.alumni.component.common.entity.post.PostLikeEntity;
import com.szu.alumni.component.common.enums.PostActionEnum;
import com.szu.alumni.component.kafka.constant.KafkaConstants;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.post.PostLikeDao;
import com.szu.alumni.framework.kafka.core.BatchConsumerQueueManager;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 帖子点赞 Kafka 消费者
 * 负责消费点赞相关的 Kafka 消息并同步到数据库
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PostLikeKafkaConsumer {

    private final PostLikeDao postLikeDao;
    private final PostDao postDao;
    private final RedisClient redisClient;

    @Value("${post.batch.queue-capacity:10000}")
    private int queueCapacity;

    @Value("${post.batch.batch-size:500}")
    private int batchSize;

    @Value("${post.batch.schedule-interval:5}")
    private int scheduleInterval;

    private BatchConsumerQueueManager<PostLikeMessage> queueManager;

    @PostConstruct
    public void init() {
        // 创建独立的队列管理器实例
        queueManager = new BatchConsumerQueueManager<PostLikeMessage>(
                queueCapacity, batchSize, scheduleInterval, "PostLike");
        queueManager.init();
        
        // 设置批量消费回调
        queueManager.setCallback(this::batchConsume);
        
        log.info("PostLikeKafkaConsumer 初始化完成");
    }

    @PreDestroy
    public void destroy() {
        if (queueManager != null) {
            queueManager.destroy();
        }
        log.info("PostLikeKafkaConsumer 已销毁");
    }

    /**
     * 监听 Kafka 消息
     */
    @KafkaListener(
            topics = "${post.kafka.topic.like}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(List<PostLikeMessage> messages, Acknowledgment ack) {
        try {
            log.info("收到点赞消息批次: size={}", messages.size());

            // 将消息放入内存队列
            boolean success = queueManager.offerAll(messages);

            if (success) {
                // 消息成功放入队列，提交 offset
                ack.acknowledge();
                log.debug("Kafka offset 提交成功");
            } else {
                log.error("消息放入队列失败，不提交 offset");
            }

        } catch (Exception e) {
            log.error("消费点赞消息异常", e);
            // 不提交 offset，等待重新消费
        }
    }

    /**
     * 批量消费业务逻辑
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchConsume(List<PostLikeMessage> messages) {
        if (messages == null || messages.isEmpty()) {
            return;
        }

        log.info("开始批量处理点赞消息: size={}", messages.size());

        // 1. 优化：抵消同一批次中相同用户的点赞/取消操作
        OptimizedMessages optimizedMessages = optimizeMessages(messages);

        log.info("消息优化完成: 原始={}, 点赞={}, 取消={}, 抵消={}",
                messages.size(),
                optimizedMessages.likeMessages.size(),
                optimizedMessages.unlikeMessages.size(),
                optimizedMessages.cancelledCount);

        // 2. 批量插入点赞记录
        if (!optimizedMessages.likeMessages.isEmpty()) {
            batchInsertLikes(optimizedMessages.likeMessages);
        }

        // 3. 批量删除点赞记录
        if (!optimizedMessages.unlikeMessages.isEmpty()) {
            batchDeleteLikes(optimizedMessages.unlikeMessages);
        }

        // 4. 批量更新帖子点赞数 (从 Redis 同步)
        syncLikeCountFromRedis(messages);

        // 5. 删除 Redis 标签
        removeSyncTags(messages);

        log.info("批量处理点赞消息完成");
    }

    /**
     * 优化消息：抵消同一批次中相同用户对同一帖子的点赞和取消操作
     * 策略：按 (postId, userId) 分组，按时间排序，只保留最终状态
     */
    private OptimizedMessages optimizeMessages(List<PostLikeMessage> messages) {
        // 按 (postId, userId) 分组
        Map<String, List<PostLikeMessage>> groupedMessages = messages.stream()
                .collect(Collectors.groupingBy(msg -> msg.getPostId() + "_" + msg.getUserId()));

        List<PostLikeMessage> finalLikeMessages = new ArrayList<>();
        List<PostLikeMessage> finalUnlikeMessages = new ArrayList<>();
        int cancelledCount = 0;

        // 处理每个分组
        for (Map.Entry<String, List<PostLikeMessage>> entry : groupedMessages.entrySet()) {
            List<PostLikeMessage> group = entry.getValue();
            
            // 1. 按时间排序，最新的在最前面（降序）
            group.sort(Comparator.comparing(PostLikeMessage::getOperateTime).reversed());
            
            // 2. 统计点赞和取消点赞的数量
            long unlikeCount = group.stream()
                    .filter(msg -> msg.getAction() == PostActionEnum.UNLIKE)
                    .count();
            long likeCount = group.size() - unlikeCount;
            
            // 3. 计算需要保留的数量 c = |a - b|
            int keepCount = Math.abs((int) (unlikeCount - likeCount));
            
            // 记录抵消的消息数量
            cancelledCount += group.size() - keepCount;
            
            // 4. 如果没有需要保留的消息（完全抵消），跳过
            if (keepCount == 0) {
                log.debug("消息完全抵消: postId={}, userId={}, 点赞={}, 取消={}",
                        group.getFirst().getPostId(), group.getFirst().getUserId(), likeCount, unlikeCount);
                continue;
            }
            
            // 5. 判断哪方获胜，并保留前 keepCount 条消息
            if (unlikeCount > likeCount) {
                // UNLIKE 获胜，保留最新的 keepCount 条 UNLIKE 消息
                group.stream()
                        .filter(msg -> msg.getAction() == PostActionEnum.UNLIKE)
                        .limit(keepCount)
                        .forEach(finalUnlikeMessages::add);
                
                log.debug("取消点赞获胜: postId={}, userId={}, 保留={}, 抵消={}", 
                        group.getFirst().getPostId(), group.getFirst().getUserId(), keepCount, cancelledCount);
            } else {
                // LIKE 获胜，保留最新的 keepCount 条 LIKE 消息
                group.stream()
                        .filter(msg -> msg.getAction() == PostActionEnum.LIKE)
                        .limit(keepCount)
                        .forEach(finalLikeMessages::add);
                
                log.debug("点赞获胜: postId={}, userId={}, 保留={}, 抵消={}",
                        group.getFirst().getPostId(), group.getFirst().getUserId(), keepCount, cancelledCount);
            }
        }

        return new OptimizedMessages(finalLikeMessages, finalUnlikeMessages, cancelledCount);
    }

    /**
     * 优化后的消息结果
     */
    @AllArgsConstructor
    private static class OptimizedMessages {
        final List<PostLikeMessage> likeMessages;
        final List<PostLikeMessage> unlikeMessages;
        final int cancelledCount;
    }

    /**
     * 批量插入点赞记录
     */
    private void batchInsertLikes(List<PostLikeMessage> messages) {
        List<PostLikeEntity> likes = messages.stream()
                .map(msg -> {
                    PostLikeEntity like = new PostLikeEntity();
                    like.setPostId(msg.getPostId());
                    like.setUserId(msg.getUserId());
                    like.setCreateTime(msg.getOperateTime());
                    return like;
                })
                .collect(Collectors.toList());

        // MyBatis Plus 批量插入
        try {
            postLikeDao.saveBatch(likes);
            log.info("批量插入点赞记录: size={}", likes.size());
        } catch (Exception e) {
            log.error("批量插入点赞记录失败", e);
        }
    }

    /**
     * 批量删除点赞记录
     */
    private void batchDeleteLikes(List<PostLikeMessage> messages) {
        for (PostLikeMessage msg : messages) {
            try {
                postLikeDao.deleteByPostIdAndUserId(msg.getPostId(), msg.getUserId());
            } catch (Exception e) {
                log.error("删除点赞记录失败: postId={}, userId={}", msg.getPostId(), msg.getUserId(), e);
            }
        }

        log.info("批量删除点赞记录: size={}", messages.size());
    }

    /**
     * 从 Redis 同步点赞数到 MySQL
     */
    private void syncLikeCountFromRedis(List<PostLikeMessage> messages) {
        // 去重获取所有 postId
        List<Long> postIds = messages.stream()
                .map(PostLikeMessage::getPostId)
                .distinct()
                .toList();

        for (Long postId : postIds) {
            try {
                // 从 Redis 获取最新点赞数
                Long likeCount = redisClient.getPostLikeCount(postId);

                if (likeCount != null && likeCount > 0) {
                    // 更新到 MySQL
                    postDao.updateLikeCount(postId, likeCount.intValue());
                    log.debug("同步点赞数: postId={}, count={}", postId, likeCount);
                }
            } catch (Exception e) {
                log.error("同步点赞数失败: postId={}", postId, e);
            }
        }
    }

    /**
     * 删除 Redis 同步标签 (使用 messageId)
     */
    private void removeSyncTags(List<PostLikeMessage> messages) {
        // 提取所有 messageId
        String[] messageIds = messages.stream()
                .map(PostLikeMessage::getMessageId)
                .filter(Objects::nonNull)
                .toArray(String[]::new);

        if (messageIds.length > 0) {
            // 批量删除标签
            redisClient.srem(KafkaConstants.KAFKA_PENDING_SYNC_LIKE, messageIds);
            log.info("删除同步标签: size={}", messageIds.length);
        }
    }
}

