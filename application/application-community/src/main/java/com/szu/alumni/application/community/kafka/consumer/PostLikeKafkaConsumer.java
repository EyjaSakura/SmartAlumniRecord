package com.szu.alumni.application.community.kafka.consumer;

import com.szu.alumni.component.common.dto.kafka.PostLikeMessage;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.post.PostLikeDao;
import com.szu.alumni.component.common.entity.post.PostLikeEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 帖子点赞 Kafka 消费者
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PostLikeKafkaConsumer {

    private final BatchConsumerQueueManager<PostLikeMessage> queueManager;
    private final PostLikeDao postLikeDao;
    private final PostDao postDao;
    private final StringRedisTemplate redisTemplate;

    @PostConstruct
    public void init() {
        // 设置批量消费回调
        queueManager.setCallback(this::batchConsume);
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

        // 1. 分类处理：点赞 vs 取消点赞
        List<PostLikeMessage> likeMessages = messages.stream()
                .filter(msg -> "LIKE".equals(msg.getAction()))
                .collect(Collectors.toList());

        List<PostLikeMessage> unlikeMessages = messages.stream()
                .filter(msg -> "UNLIKE".equals(msg.getAction()))
                .collect(Collectors.toList());

        // 2. 批量插入点赞记录
        if (!likeMessages.isEmpty()) {
            batchInsertLikes(likeMessages);
        }

        // 3. 批量删除点赞记录
        if (!unlikeMessages.isEmpty()) {
            batchDeleteLikes(unlikeMessages);
        }

        // 4. 批量更新帖子点赞数 (从 Redis 同步)
        syncLikeCountFromRedis(messages);

        // 5. 删除 Redis 标签
        removeSyncTags(messages);

        log.info("批量处理点赞消息完成: 点赞={}, 取消={}", likeMessages.size(), unlikeMessages.size());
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
                .collect(Collectors.toList());

        for (Long postId : postIds) {
            try {
                // 从 Redis 获取最新点赞数
                String countKey = "post:like:count:" + postId;
                String countStr = redisTemplate.opsForValue().get(countKey);
                
                if (countStr != null) {
                    Integer likeCount = Integer.parseInt(countStr);
                    // 更新到 MySQL
                    postDao.updateLikeCount(postId, likeCount);
                    log.debug("同步点赞数: postId={}, count={}", postId, likeCount);
                }
            } catch (Exception e) {
                log.error("同步点赞数失败: postId={}", postId, e);
            }
        }
    }

    /**
     * 删除 Redis 同步标签
     */
    private void removeSyncTags(List<PostLikeMessage> messages) {
        List<Long> postIds = messages.stream()
                .map(PostLikeMessage::getPostId)
                .distinct()
                .collect(Collectors.toList());

        String[] postIdStrings = postIds.stream()
                .map(String::valueOf)
                .toArray(String[]::new);

        // 批量删除标签
        redisTemplate.opsForSet().remove("pending:sync:like", (Object[]) postIdStrings);
        
        log.info("删除同步标签: size={}", postIds.size());
    }
}

