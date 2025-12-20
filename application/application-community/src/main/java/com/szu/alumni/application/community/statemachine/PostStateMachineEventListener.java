package com.szu.alumni.application.community.statemachine;

import com.szu.alumni.component.common.enums.PostEventEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.statemachine.annotation.OnTransition;
import org.springframework.statemachine.annotation.WithStateMachine;
import org.springframework.stereotype.Component;

/**
 * 帖子状态机事件监听器
 * <p>
 * 使用 Spring State Machine 的注解监听器机制
 * 监听特定的状态转换，执行相应的业务逻辑：
 * 1. 发送通知消息
 * 2. 更新缓存
 * 3. 记录操作日志
 * 4. 统计数据
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@WithStateMachine(name = "postStateMachineFactory")
public class PostStateMachineEventListener {

    // ========== 审核通过相关 ==========

    /**
     * 监听：审核中 -> 正常（审核通过）
     */
    @OnTransition(source = "REVIEWING", target = "NORMAL")
    public void onApprove(Message<PostEventEnum> message) {
        Long postId = message.getHeaders().get("postId", Long.class);
        log.info("【状态转换】审核通过：帖子ID={}", postId);
        
        // TODO: 发送通知给用户："您的帖子已审核通过"
        // TODO: 更新缓存：将帖子加入到公开可见的缓存列表
        // TODO: 统计：增加审核通过数量
        // TODO: 可能需要推送到消息队列，触发其他业务（如推荐系统）
    }

    /**
     * 监听：已屏蔽 -> 正常（人工审核通过）
     */
    @OnTransition(source = "BLOCKED", target = "NORMAL")
    public void onManualApprove(Message<PostEventEnum> message) {
        Long postId = message.getHeaders().get("postId", Long.class);
        Long operatorId = message.getHeaders().get("operatorId", Long.class);
        String reason = message.getHeaders().get("reason", String.class);
        
        log.info("【状态转换】人工审核通过：帖子ID={}，操作员ID={}，原因={}", postId, operatorId, reason);
        
        // TODO: 发送通知给用户："您的帖子已被管理员审核通过"
        // TODO: 更新缓存
        // TODO: 记录操作日志
    }

    // ========== 屏蔽相关 ==========

    /**
     * 监听：审核中 -> 已屏蔽（自动审核屏蔽）
     */
    @OnTransition(source = "REVIEWING", target = "BLOCKED")
    public void onBlock(Message<PostEventEnum> message) {
        Long postId = message.getHeaders().get("postId", Long.class);
        log.warn("【状态转换】自动审核屏蔽：帖子ID={}", postId);
        
        // TODO: 发送通知给用户："您的帖子因违规已被屏蔽"
        // TODO: 更新缓存：从公开可见的缓存列表中移除
        // TODO: 统计：增加屏蔽数量
        // TODO: 记录违规日志，用于用户信用评分
    }

    /**
     * 监听：正常 -> 已屏蔽（后续发现违规或人工屏蔽）
     */
    @OnTransition(source = "NORMAL", target = "BLOCKED")
    public void onManualBlock(Message<PostEventEnum> message) {
        Long postId = message.getHeaders().get("postId", Long.class);
        Long operatorId = message.getHeaders().get("operatorId", Long.class);
        String reason = message.getHeaders().get("reason", String.class);
        
        log.warn("【状态转换】人工屏蔽：帖子ID={}，操作员ID={}，原因={}", postId, operatorId, reason);
        
        // TODO: 发送通知给用户："您的帖子因违规已被管理员屏蔽"
        // TODO: 更新缓存
        // TODO: 记录违规日志
    }

    // ========== 人工复核相关 ==========

    /**
     * 监听：审核中状态的内部转换（需要人工复核）
     */
    @OnTransition(source = "REVIEWING", target = "REVIEWING")
    public void onManualReview(Message<PostEventEnum> message) {
        Long postId = message.getHeaders().get("postId", Long.class);
        log.warn("【状态转换】需要人工复核：帖子ID={}", postId);
        
        // TODO: 发送通知给管理员："有帖子需要人工复核"
        // TODO: 将帖子加入到人工复核队列
        // TODO: 统计：增加人工复核数量
    }

    // ========== 删除相关 ==========

    /**
     * 监听：正常 -> 已删除
     */
    @OnTransition(source = "NORMAL", target = "DELETED")
    public void onDeleteFromNormal(Message<PostEventEnum> message) {
        Long postId = message.getHeaders().get("postId", Long.class);
        log.info("【状态转换】删除帖子（来自正常状态）：帖子ID={}", postId);
        
        // TODO: 清理相关数据：评论、点赞等
        // TODO: 清理缓存
        // TODO: 清理OSS文件（图片、视频）
    }

    /**
     * 监听：已屏蔽 -> 已删除
     */
    @OnTransition(source = "BLOCKED", target = "DELETED")
    public void onDeleteFromBlocked(Message<PostEventEnum> message) {
        Long postId = message.getHeaders().get("postId", Long.class);
        log.info("【状态转换】删除帖子（来自屏蔽状态）：帖子ID={}", postId);
        
        // TODO: 清理相关数据
        // TODO: 清理缓存
        // TODO: 清理OSS文件
    }

    // ========== 通用业务方法 ==========

    /**
     * 发送用户通知（TODO: 实现）
     *
     * @param userId  用户ID
     * @param message 通知消息
     */
    private void sendNotification(Long userId, String message) {
        // TODO: 调用通知服务发送通知
        log.debug("发送通知：用户ID={}，消息={}", userId, message);
    }

    /**
     * 更新帖子缓存（TODO: 实现）
     *
     * @param postId 帖子ID
     */
    private void updatePostCache(Long postId) {
        // TODO: 更新Redis缓存
        log.debug("更新帖子缓存：帖子ID={}", postId);
    }

    /**
     * 清理帖子缓存（TODO: 实现）
     *
     * @param postId 帖子ID
     */
    private void clearPostCache(Long postId) {
        // TODO: 清理Redis缓存
        log.debug("清理帖子缓存：帖子ID={}", postId);
    }

    /**
     * 记录操作日志（TODO: 实现）
     *
     * @param postId     帖子ID
     * @param operatorId 操作员ID
     * @param action     操作动作
     * @param reason     操作原因
     */
    private void recordOperationLog(Long postId, Long operatorId, String action, String reason) {
        // TODO: 保存操作日志到数据库
        log.debug("记录操作日志：帖子ID={}，操作员ID={}，动作={}，原因={}", 
                postId, operatorId, action, reason);
    }
}

