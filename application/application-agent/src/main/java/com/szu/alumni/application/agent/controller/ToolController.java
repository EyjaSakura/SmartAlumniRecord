package com.szu.alumni.application.agent.controller;

import com.szu.alumni.application.agent.utils.DateTimeTools;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * 工具调用演示控制器
 * 展示如何在 Spring AI 中使用工具（Function Calling）
 */
@RestController
public class ToolController {
    
    @Resource(name = "qwenClient")
    private ChatClient qwenClient;
    
    /**
     * 支持工具调用的聊天接口
     * @param msg 用户输入的消息（例如：现在几点了？）
     * @return 流式返回 AI 的响应内容
     */
    @GetMapping("/tool")
    public Flux<String> chat(@RequestParam(name = "msg", defaultValue = "你是谁现在几点") String msg) {
        return qwenClient.prompt(msg)
                .tools(new DateTimeTools()) // 注册时间工具，AI 会根据用户问题自动决定是否调用
                .stream() // 以流式方式返回结果
                .content(); // 提取响应内容
    }

    @Resource(name = "qwen")
    private ChatModel qwen;

    /**
     * 使用 ChatModel 调用工具的接口（非流式）
     * @param msg 用户输入的消息（例如：现在几点了？）
     * @return AI 的完整响应内容
     */
    @GetMapping("/toolcall/chat")
    public String chatWithModel(@RequestParam(name = "msg", defaultValue = "你是谁现在几点") String msg) {
        // 1. 工具注册到工具集合里
        ToolCallback[] tools = ToolCallbacks.from(new DateTimeTools());
        
        // 2. 将工具集配置进ChatOptions对象
        ChatOptions options = ToolCallingChatOptions.builder().toolCallbacks(tools).build();
        
        // 3. 构建提示词
        Prompt prompt = new Prompt(msg, options);
        
        // 4. 调用大模型
        return qwen.call(prompt).getResult().getOutput().getText();
    }

}
