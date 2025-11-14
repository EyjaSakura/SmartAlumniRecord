package com.szu.alumni.application.agent.config.chat.factory;

import com.alibaba.cloud.ai.memory.redis.RedisChatMemoryRepository;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.context.annotation.Configuration;

/**
 * ChatClient构造工厂
 */
@Configuration
public class ClientFactory {
    @Resource
    private RedisChatMemoryRepository redisChatMemoryRepository;

    /**
     * 创建基于redis的记忆会话的ChatClient
     */
    public ChatClient build(ChatModel chatModel, String modelName) {
        // 创建基于redis的记忆会话
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(redisChatMemoryRepository)// 基于redis的记忆会话
                .maxMessages(10) // 最多保存10条消息
                .build();
        return ChatClient.builder(chatModel)
                .defaultOptions(ChatOptions.builder().model(modelName).build())
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();

    }
}
