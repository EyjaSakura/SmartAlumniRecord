package com.szu.alumni.application.community.statemachine;

import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.entity.post.PostReviewEntity;
import com.szu.alumni.component.common.enums.PostEventEnum;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.post.PostReviewDao;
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

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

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

    /**
     * 状态机缓存
     * <p>
     * 维护帖子ID与状态机实例的映射关系，使用 ConcurrentHashMap 确保线程安全
     * 支持高并发场景下的状态机复用，避免频繁创建状态机实例
     */
    private final ConcurrentMap<Long, StateMachine<PostStatusEnum, PostEventEnum>> stateMachineCache = new ConcurrentHashMap<>();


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

                // 更新帖子状态
                PostEntity postEntity = new PostEntity();
                postEntity.setId(postId);
                postEntity.setStatus(newStatus);
                postDao.updateById(postEntity);

                // 帖子审核记录
                PostReviewEntity review = PostReviewEntity.createReview(postId, operatorId, reason + " 目前状态：" + newStatus.getDescription());
                postReviewDao.save(review);

                log.info("帖子状态持久化成功（人工操作）：帖子ID={}，新状态={}，操作员ID={}", 
                        postId, newStatus.getDescription(), operatorId);
            }
        } else {
            log.error("帖子状态变更失败（人工操作）：帖子ID={}，当前状态={}，触发事件={}，操作员ID={}，原因={}",
                    postId, sourceStatus.getDescription(), event.getDescription(), operatorId, reason);
        }

        return result;
    }

    /**
     * 获取或创建帖子对应的状态机实例
     * <p>
     * 实现逻辑：
     * 1. 使用 computeIfAbsent 确保原子性操作
     * 2. 如果缓存中不存在，则创建新的状态机实例
     * 3. 重置状态机到数据库中的当前状态
     * 4. 启动状态机，使其处于活动状态
     *
     * @param postId 帖子ID
     * @param status 帖子当前状态（从数据库读取）
     * @return 状态机实例
     */
    private StateMachine<PostStatusEnum, PostEventEnum> getOrCreateStateMachine(Long postId, PostStatusEnum status) {
        // 使用 computeIfAbsent 确保原子性：不存在则创建，存在则直接返回
        return stateMachineCache.computeIfAbsent(postId, k -> {
            log.debug("创建新的状态机实例：帖子ID={}，初始状态={}", postId, status.getDescription());
            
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
        StateMachine<PostStatusEnum, PostEventEnum> removed = stateMachineCache.remove(postId);
        if (removed != null) {
            removed.stopReactively().block();
            log.info("清除状态机缓存：帖子ID={}", postId);
        }
    }

    /**
     * 清除所有状态机缓存
     * <p>
     * 用于应用关闭或定时清理
     */
    public void clearAllStateMachineCache() {
        Integer size = stateMachineCache.size();
        stateMachineCache.values().forEach(sm -> sm.stopReactively().block());
        stateMachineCache.clear();
        log.info("清除所有状态机缓存，数量={}", size);
    }

    /**
     * 获取缓存中的状态机数量
     * 
     * @return 缓存数量
     */
    public int getCacheSize() {
        return stateMachineCache.size();
    }
}

