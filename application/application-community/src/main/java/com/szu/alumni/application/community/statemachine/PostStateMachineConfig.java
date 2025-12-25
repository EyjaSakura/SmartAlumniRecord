package com.szu.alumni.application.community.statemachine;

import com.szu.alumni.component.common.enums.PostEventEnum;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.StateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineConfigurationConfigurer;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;
import org.springframework.statemachine.listener.StateMachineListener;
import org.springframework.statemachine.listener.StateMachineListenerAdapter;
import org.springframework.statemachine.state.State;

import java.util.EnumSet;

/**
 * 帖子状态机配置
 * 使用 Spring State Machine 框架实现帖子审核状态流转
 * 
 * <p>状态流转规则：
 * <pre>
 * REVIEWING（审核中）
 *    ├─ APPROVE事件 ───→ NORMAL（正常）
 *    ├─ BLOCK事件 ─────→ BLOCKED（已屏蔽）
 *    └─ MANUAL_REVIEW ─→ REVIEWING（保持审核中，等待人工）
 * 
 * NORMAL（正常）
 *    ├─ BLOCK事件 ─────→ BLOCKED（已屏蔽）
 *    ├─ MANUAL_BLOCK ──→ BLOCKED（已屏蔽）
 *    └─ DELETE事件 ────→ DELETED（已删除）
 * 
 * BLOCKED（已屏蔽）
 *    ├─ MANUAL_APPROVE ─→ NORMAL（正常）
 *    └─ DELETE事件 ────→ DELETED（已删除）
 * 
 * DELETED（已删除）
 *    └─ 终态，不可再流转
 * </pre>
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Configuration
@EnableStateMachineFactory(name = "postStateMachineFactory")
public class PostStateMachineConfig extends StateMachineConfigurerAdapter<PostStatusEnum, PostEventEnum> {

    /**
     * 配置状态机的状态
     * 
     * @param states 状态配置器
     * @throws Exception 配置异常
     */
    @Override
    public void configure(StateMachineStateConfigurer<PostStatusEnum, PostEventEnum> states) throws Exception {
        states
                .withStates()
                // 设置初始状态为 REVIEWING（审核中）
                .initial(PostStatusEnum.REVIEWING)
                // 注册所有状态
                .states(EnumSet.allOf(PostStatusEnum.class))
                // 设置终态为 DELETED（已删除）
                .end(PostStatusEnum.DELETED);
    }

    /**
     * 配置状态机的状态转换
     * 定义从源状态通过某个事件转换到目标状态的规则
     * 
     * @param transitions 状态转换配置器
     * @throws Exception 配置异常
     */
    @Override
    public void configure(StateMachineTransitionConfigurer<PostStatusEnum, PostEventEnum> transitions) throws Exception {
        transitions
                // ========== REVIEWING（审核中）的状态转换 ==========
                // 审核通过：REVIEWING -> NORMAL
                .withExternal()
                    .source(PostStatusEnum.REVIEWING)
                    .target(PostStatusEnum.NORMAL)
                    .event(PostEventEnum.APPROVE)
                .and()
                
                // 审核屏蔽：REVIEWING -> BLOCKED
                .withExternal()
                    .source(PostStatusEnum.REVIEWING)
                    .target(PostStatusEnum.BLOCKED)
                    .event(PostEventEnum.BLOCK)
                .and()

                // 人工审核通过：REVIEWING -> NORMAL
                .withExternal()
                .source(PostStatusEnum.REVIEWING)
                .target(PostStatusEnum.NORMAL)
                .event(PostEventEnum.MANUAL_APPROVE)
                .and()

                // 人工审核屏蔽：REVIEWING -> BLOCKED
                .withExternal()
                .source(PostStatusEnum.REVIEWING)
                .target(PostStatusEnum.BLOCKED)
                .event(PostEventEnum.MANUAL_BLOCK)
                .and()
                
                // 人工复核：REVIEWING -> REVIEWING（内部转换，保持当前状态）
                .withInternal()
                    .source(PostStatusEnum.REVIEWING)
                    .event(PostEventEnum.MANUAL_REVIEW)
                .and()
                
                // ========== NORMAL（正常）的状态转换 ==========
                // 自动屏蔽：NORMAL -> BLOCKED
                .withExternal()
                    .source(PostStatusEnum.NORMAL)
                    .target(PostStatusEnum.BLOCKED)
                    .event(PostEventEnum.BLOCK)
                .and()
                
                // 人工屏蔽：NORMAL -> BLOCKED
                .withExternal()
                    .source(PostStatusEnum.NORMAL)
                    .target(PostStatusEnum.BLOCKED)
                    .event(PostEventEnum.MANUAL_BLOCK)
                .and()
                
                // 删除：NORMAL -> DELETED
                .withExternal()
                    .source(PostStatusEnum.NORMAL)
                    .target(PostStatusEnum.DELETED)
                    .event(PostEventEnum.DELETE)
                .and()

                // 修改：NORMAL -> REVIEWING
                .withExternal()
                    .source(PostStatusEnum.NORMAL)
                    .target(PostStatusEnum.REVIEWING)
                    .event(PostEventEnum.MODIFY)
                .and()

                // 审核通过：NORMAL -> NORMAL
                .withExternal()
                    .source(PostStatusEnum.NORMAL)
                    .target(PostStatusEnum.NORMAL)
                    .event(PostEventEnum.MANUAL_APPROVE)
                .and()
                
                // ========== BLOCKED（已屏蔽）的状态转换 ==========
                // 人工审核通过：BLOCKED -> NORMAL
                .withExternal()
                    .source(PostStatusEnum.BLOCKED)
                    .target(PostStatusEnum.NORMAL)
                    .event(PostEventEnum.MANUAL_APPROVE)
                .and()
                
                // 删除：BLOCKED -> DELETED
                .withExternal()
                    .source(PostStatusEnum.BLOCKED)
                    .target(PostStatusEnum.DELETED)
                    .event(PostEventEnum.DELETE);
    }

    /**
     * 配置状态机的全局配置
     * 
     * @param config 配置器
     * @throws Exception 配置异常
     */
    @Override
    public void configure(StateMachineConfigurationConfigurer<PostStatusEnum, PostEventEnum> config) throws Exception {
        config
                .withConfiguration()
                // 自动启动状态机
                .autoStartup(true)
                // 注册状态机监听器
                .listener(stateMachineListener());
    }

    /**
     * 创建状态机监听器
     * 监听状态转换过程，记录日志并执行后续业务逻辑
     * 
     * @return 状态机监听器
     */
    @Bean
    public StateMachineListener<PostStatusEnum, PostEventEnum> stateMachineListener() {
        return new StateMachineListenerAdapter<PostStatusEnum, PostEventEnum>() {
            
            /**
             * 状态变更回调
             * 
             * @param from 源状态
             * @param to 目标状态
             */
            @Override
            public void stateChanged(State<PostStatusEnum, PostEventEnum> from, State<PostStatusEnum, PostEventEnum> to) {
                if (from != null && to != null && from.getId() != to.getId()) {
                    log.info("帖子状态变更: {} -> {}", 
                            from.getId().getDescription(), 
                            to.getId().getDescription());
                } else if (from == null && to != null) {
                    log.info("帖子初始化状态: {}", to.getId().getDescription());
                }
            }
        };
    }
}

