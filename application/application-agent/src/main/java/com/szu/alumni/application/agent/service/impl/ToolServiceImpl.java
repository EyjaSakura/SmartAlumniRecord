package com.szu.alumni.application.agent.service.impl;

import com.szu.alumni.application.agent.service.ToolService;
import com.szu.alumni.application.agent.utils.DateTimeTools;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class ToolServiceImpl implements ToolService {
    @Resource(name = "qwenClient")
    private ChatClient qwenClient;
    @Resource(name = "qwen")
    private ChatModel qwen;

    @Override
    public Flux<String> chat(String msg) {
        return qwenClient.prompt(msg)
                .tools(new DateTimeTools()) // 注册时间工具，AI 会根据用户问题自动决定是否调用
                .stream() // 以流式方式返回结果
                .content(); // 提取响应内容

        /*// 1. 工具注册到工具集合里
        ToolCallback[] tools = ToolCallbacks.from(new DateTimeTools());

        // 2. 将工具集配置进ChatOptions对象
        ChatOptions options = ToolCallingChatOptions.builder().toolCallbacks(tools).build();

        // 3. 构建提示词
        Prompt prompt = new Prompt(msg, options);

        // 4. 调用大模型
        return qwen.call(prompt).getResult().getOutput().getText();*/
    }
}
