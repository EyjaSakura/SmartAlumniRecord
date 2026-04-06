package com.szu.alumni.application.community.statemachine;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.RemovalCause;
import com.szu.alumni.application.community.embedding.PostEmbeddingGenerator;
import com.szu.alumni.application.community.service.recommend.VectorStoreService;
import com.szu.alumni.component.cache.template.CacheAsyncHelper;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.entity.post.PostReviewEntity;
import com.szu.alumni.component.common.enums.PostEventEnum;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.feign.client.agent.PostTagClient;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.post.PostReviewDao;
import com.szu.alumni.framework.base.response.Result;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.state.State;
import org.springframework.statemachine.support.DefaultStateMachineContext;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 帖子状态机处理器
 * <p>
 * 负责管理帖子状态机的生命周期和状态转换，核心功能：
 * 1. 维护帖子ID与状态机实例的映射关系（缓存）
 * 2. 根据帖子当前状态创建或重置状态机
 * 3. 处理状态转换事件并持久化到数据库
 * 4. 确保状态机与数据库状态的一致性
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
public class PostStateMachineHandler {

    /**
     * 消息头键 - 用于在状态机事件中传递帖子ID
     */
    private static final String POST_ID_HEADER = "postId";

    /**
     * 消息头键 - 用于在状态机事件中传递操作员ID
     */
    private static final String OPERATOR_ID_HEADER = "operatorId";

    /**
     * 消息头键 - 用于在状态机事件中传递操作原因
     */
    private static final String REASON_HEADER = "reason";

    @Resource
    private PostDao postDao;

    @Resource
    private PostReviewDao postReviewDao;

    @Resource
    private StateMachineFactory<PostStatusEnum, PostEventEnum> postStateMachineFactory;

    // 帖子审核通过后，立即异步生成向量并存入 RedisStack，无需等待每日凌晨定时任务
    @Resource
    private PostEmbeddingGenerator postEmbeddingGenerator;

    @Resource
    private VectorStoreService vectorStoreService;

    @Resource
    private CacheAsyncHelper cacheAsyncHelper;

    @Resource
    private PostTagClient postTagClient;

    /**
     * 状态机缓存（使用Caffeine，解决内存泄漏问题）
     * <p>
     * 缓存策略：
     * 1. 审核中的帖子：使用LRU淘汰，最多缓存10000个，30分钟未访问自动过期
     * 2. 非审核中的帖子：使用后立即移除（在状态变更时主动淘汰）
     * 
     * 优势：
     * - 防止内存无限增长
     * - 审核中的帖子需要频繁状态流转，保留在缓存中
     * - 非审核中的帖子状态稳定，不需要长期缓存
     */
    private Cache<Long, StateMachine<PostStatusEnum, PostEventEnum>> stateMachineCache;

    @PostConstruct
    public void initCache() {
        // 初始化Caffeine缓存
        stateMachineCache = Caffeine.newBuilder()
                .maximumSize(10000)  // 最多缓存10000个状态机实例
                .expireAfterAccess(30, TimeUnit.MINUTES)  // 30分钟未访问自动过期
                .removalListener((Long key, StateMachine<PostStatusEnum, PostEventEnum> value, RemovalCause cause) -> {
                    // 缓存移除时，停止状态机
                    if (value != null) {
                        try {
                            value.stopReactively().block();
                            log.debug("状态机缓存移除：postId={}, 原因={}", key, cause);
                        } catch (Exception e) {
                            log.warn("停止状态机失败：postId={}", key, e);
                        }
                    }
                })
                .build();
        
        log.info("状态机缓存初始化完成：maxSize=10000, expireAfterAccess=30min");
    }


    /**
     * 处理帖子状态变更事件（带操作员信息）
     * <p>
     * 用于人工审核场景，记录操作员ID和操作原因
     *
     * @param postId       帖子ID
     * @param sourceStatus 当前帖子状态
     * @param event        触发状态变更的事件
     * @param operatorId   操作员ID
     * @param reason       操作原因
     * @return 状态转换是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean handleEventWithState(Long postId, PostStatusEnum sourceStatus, PostEventEnum event, 
                                        Long operatorId, String reason) {
        log.info("处理帖子状态变更（人工操作）：帖子ID={}，当前状态={}，触发事件={}，操作员ID={}，原因={}", 
                postId, sourceStatus.getDescription(), event.getDescription(), operatorId, reason);

        // 1. 从缓存获取或创建状态机实例
        StateMachine<PostStatusEnum, PostEventEnum> stateMachine = getOrCreateStateMachine(postId, sourceStatus);

        // 2. 构建包含事件、帖子ID、操作员信息的消息
        Message<PostEventEnum> message = MessageBuilder
                .withPayload(event)
                .setHeader(POST_ID_HEADER, postId)
                .setHeader(OPERATOR_ID_HEADER, operatorId)
                .setHeader(REASON_HEADER, reason)
                .build();

        // 3. 发送事件到状态机
        boolean result = stateMachine.sendEvent(message);

        // 4. 持久化状态变更
        if (result) {
            State<PostStatusEnum, PostEventEnum> currentState = stateMachine.getState();
            if (currentState != null) {
                PostStatusEnum newStatus = currentState.getId();

                // 先读取数据库完整实体，避免仅更新状态导致其他字段处理不完整。
                PostEntity postEntity = postDao.getById(postId);
                if (postEntity == null) {
                    log.error("帖子状态持久化失败：帖子不存在，postId={}", postId);
                    return false;
                }
                // 更新目标状态到实体，统一走一次 updateById 持久化。
                postEntity.setStatus(newStatus);
                // 状态为 NORMAL 且标签为空时，调用 agent 服务自动生成标准标签。
                fillTagsWhenPublish(postEntity, newStatus);
                // 持久化状态与可能新增的标签。
                postDao.updateById(postEntity);

                // 帖子审核记录
                PostReviewEntity review = PostReviewEntity.createReview(postId, operatorId, reason + " 目前状态：" + newStatus.getDescription());
                postReviewDao.save(review);

                log.info("帖子状态持久化成功（人工操作）：帖子ID={}，新状态={}，操作员ID={}", 
                        postId, newStatus.getDescription(), operatorId);

                // 5. 帖子审核通过（状态变为 NORMAL）时，立即异步生成帖子向量
                // 原因：新帖子不应等到凌晨定时任务才能进入向量召回，审核通过即可推荐
                if (newStatus == PostStatusEnum.NORMAL) {
                    triggerVectorGenerationAsync(postId);
                }

                // 6. 状态变更后，如果不是审核中状态，立即从缓存中移除（节省内存）
                if (newStatus != PostStatusEnum.REVIEWING) {
                    stateMachineCache.invalidate(postId);
                    log.debug("非审核中状态，移除状态机缓存：postId={}, newStatus={}", postId, newStatus.getDescription());
                }
            }
        } else {
            log.error("帖子状态变更失败（人工操作）：帖子ID={}，当前状态={}，触发事件={}，操作员ID={}，原因={}",
                    postId, sourceStatus.getDescription(), event.getDescription(), operatorId, reason);
        }

        return result;
    }

    /**
     * 状态流转到发布态时补全标签
     *
     * @param postEntity 帖子实体
     * @param newStatus  最新状态
     */
    private void fillTagsWhenPublish(PostEntity postEntity, PostStatusEnum newStatus) {
        // 仅在审核通过且当前标签为空时触发，避免覆盖人工已设置标签。
        if (newStatus != PostStatusEnum.NORMAL || !CollectionUtils.isEmpty(postEntity.getTags())) {
            return;
        }
        try {
            // 调用 agent 远程接口，根据帖子内容生成标准标签。
            Result<List<String>> result = postTagClient.generatePostTags(postEntity.getContent());
            if (result == null || !result.isSuccess() || CollectionUtils.isEmpty(result.getData())) {
                log.warn("自动生成帖子标签失败或为空，postId={}, msg={}",
                        postEntity.getId(), result == null ? "调用结果为空" : result.getMessage());
                return;
            }
            // 回填标签到帖子实体，后续由调用方统一持久化。
            postEntity.setTags(result.getData());
            log.info("帖子自动标签生成成功，postId={}, tags={}", postEntity.getId(), result.getData());
        } catch (Exception e) {
            log.warn("自动生成帖子标签异常，postId={}", postEntity.getId(), e);
        }
    }

    /**
     * 获取或创建帖子对应的状态机实例
     * <p>
     * 实现逻辑：
     * 1. 如果是非审核中状态，直接创建临时状态机（不缓存）
     * 2. 如果是审核中状态，从缓存获取或创建（LRU淘汰）
     * 3. 重置状态机到数据库中的当前状态
     * 4. 启动状态机，使其处于活动状态
     *
     * @param postId 帖子ID
     * @param status 帖子当前状态（从数据库读取）
     * @return 状态机实例
     */
    private StateMachine<PostStatusEnum, PostEventEnum> getOrCreateStateMachine(Long postId, PostStatusEnum status) {
        // 如果不是审核中状态，直接创建临时状态机（不缓存，用完即弃）
        if (status != PostStatusEnum.REVIEWING) {
            log.debug("非审核中状态，创建临时状态机（不缓存）：postId={}, status={}", postId, status.getDescription());
            return createStateMachine(postId, status);
        }
        
        // 审核中状态，从缓存获取或创建
        StateMachine<PostStatusEnum, PostEventEnum> machine = stateMachineCache.get(postId, k -> {
            log.debug("缓存未命中，创建新的状态机实例：帖子ID={}，初始状态={}", postId, status.getDescription());
            return createStateMachine(postId, status);
        });
        
        return machine;
    }
    
    /**
     * 创建状态机实例
     * 
     * @param postId 帖子ID
     * @param status 初始状态
     * @return 状态机实例
     */
    private StateMachine<PostStatusEnum, PostEventEnum> createStateMachine(Long postId, PostStatusEnum status) {
        // 1. 从工厂创建具有唯一ID的状态机实例
        StateMachine<PostStatusEnum, PostEventEnum> machine = postStateMachineFactory.getStateMachine(String.valueOf(postId));

        // 2. 重置状态机到指定状态（从数据库读取的当前状态）
        // 先停止状态机以进入可配置状态
        machine.stopReactively().block();
        
        // 使用状态访问器重置状态机上下文，确保与数据库状态一致
        machine.getStateMachineAccessor()
                .doWithAllRegions(sma -> {
                    sma.resetStateMachineReactively(
                            new DefaultStateMachineContext<>(status, null, null, null)
                    ).block();
                });
        
        // 3. 重新启动状态机，使其处于活动状态
        machine.startReactively().block();

        log.debug("状态机实例创建成功：帖子ID={}，当前状态={}", postId, status.getDescription());
        
        return machine;
    }

    /**
     * 帖子审核通过后，异步生成向量并存入 RedisStack
     * 使用 CacheAsyncHelper 提交，避免阻塞状态机事务
     *
     * @param postId 帖子ID
     */
    private void triggerVectorGenerationAsync(Long postId) {
        cacheAsyncHelper.execute(() -> {
            try {
                // 重新从 DB 读取完整帖子（状态机中的 postEntity 只有 id+status）
                PostEntity fullPost = postDao.getById(postId);
                if (fullPost == null) {
                    log.warn("生成向量失败：帖子不存在，postId={}", postId);
                    return;
                }

                // 调用 PostEmbeddingGenerator 生成1024维语义向量（DashScope Embedding）
                float[] vector = postEmbeddingGenerator.generatePostVector(fullPost);

                // 存储到 RedisStack，立即可被向量召回索引到
                boolean success = vectorStoreService.storePostVector(postId, vector, fullPost);

                if (success) {
                    log.info("帖子审核通过后向量生成成功: postId={}", postId);
                } else {
                    log.warn("帖子审核通过后向量存储失败: postId={}", postId);
                }
            } catch (Exception e) {
                log.error("帖子审核通过后向量生成异常: postId={}", postId, e);
            }
        });
    }

    /**
     * 清除指定帖子的状态机缓存
     * <p>
     * 用于帖子删除或长时间未使用时释放内存
     *
     * @param postId 帖子ID
     */
    public void clearStateMachineCache(Long postId) {
        stateMachineCache.invalidate(postId);
        log.info("清除状态机缓存：帖子ID={}", postId);
    }

    /**
     * 清除所有状态机缓存
     * <p>
     * 用于应用关闭或定时清理
     */
    public void clearAllStateMachineCache() {
        long size = stateMachineCache.estimatedSize();
        stateMachineCache.invalidateAll();
        log.info("清除所有状态机缓存，数量={}", size);
    }

    /**
     * 获取缓存中的状态机数量
     * 
     * @return 缓存数量
     */
    public long getCacheSize() {
        return stateMachineCache.estimatedSize();
    }
    
    /**
     * 获取缓存统计信息（用于监控）
     * 
     * @return 缓存统计信息字符串
     */
    public String getCacheStats() {
        var stats = stateMachineCache.stats();
        return String.format("状态机缓存统计 - 命中率: %.2f%%, 缓存大小: %d, 命中次数: %d, 未命中次数: %d, 淘汰次数: %d",
                stats.hitRate() * 100,
                stateMachineCache.estimatedSize(),
                stats.hitCount(),
                stats.missCount(),
                stats.evictionCount());
    }
}

