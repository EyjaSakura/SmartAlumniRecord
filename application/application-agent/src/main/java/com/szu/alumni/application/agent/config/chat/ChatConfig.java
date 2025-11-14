package com.szu.alumni.application.agent.config.chat;


import com.szu.alumni.application.agent.config.chat.factory.ClientFactory;
import com.szu.alumni.application.agent.config.chat.factory.ModelFactory;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatConfig {

    @Resource
    private ModelFactory modelFactory;

    @Resource
    private ClientFactory clientFactory;

    private static final String QWEN_MODEL_NAME = "qwen-max";
    private static final String DEEPSEEK_MODEL_NAME = "deepseek-v3";

    /**
     * 创建 deepSeek 模型Bean
     * @return
     */
    @Bean("deepSeek")
    public ChatModel deepSeek() {
        return modelFactory.chatModel(DEEPSEEK_MODEL_NAME);
    }

    /**
     * 创建 qwen 模型Bean
     * @return
     */
    @Bean("qwen")
    public ChatModel qwen() {
        return modelFactory.chatModel(QWEN_MODEL_NAME);
    }

    /**
     * 创建 deepSeek 模型Client
     * @return
     */
    @Bean("deepSeekClient")
    public ChatClient deepSeekClient(@Qualifier("deepSeek") ChatModel deepSeek) {
        return clientFactory.build(deepSeek, DEEPSEEK_MODEL_NAME);
    }

    /**
     * 创建 qwen 模型Client
     * @return
     */
    @Bean("qwenClient")
    public ChatClient qwenClient(@Qualifier("qwen") ChatModel qwen) {
        return clientFactory.build(qwen, QWEN_MODEL_NAME);
    }
}
