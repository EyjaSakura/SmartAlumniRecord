package com.szu.alumni.application.agent.config.chat.factory;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelFactory {

    @Value("${spring.ai.dashscope.api-key}")
    private String dashscopeApiKey;
    /**
     * 创建支持工具调用的 ChatModel
     * @param modelName 模型名称
     * @return ChatModel 实例
     */
    public ChatModel chatModel(String modelName) {
        // 创建 DashScope API 实例
        DashScopeApi dashScopeApi = DashScopeApi.builder()
                .apiKey(dashscopeApiKey)
                .build();
        
        // 配置模型选项，启用工具调用功能
        DashScopeChatOptions dashScopeChatOptions = DashScopeChatOptions.builder()
                .withModel(modelName)
                .withEnableSearch(false) // 关闭网络搜索，专注于工具调用
                .build();
        
        // 构建并返回 ChatModel
        return DashScopeChatModel.builder()
                .dashScopeApi(dashScopeApi)
                .defaultOptions(dashScopeChatOptions)
                .build();
    }
}
