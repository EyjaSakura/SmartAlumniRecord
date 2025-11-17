package com.szu.alumni.application.agent.controller;

import com.szu.alumni.framework.auth.context.UserContextHolder;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

/**
 * 测试对话
 */
@RestController
@RequestMapping("/agent")
public class TestChatController {

    @Resource(name = "qwenClient")
    private ChatClient qwenClient;

    @PostMapping(value = "/testChat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "通用对话", description = "[agent:chat] 与智能助手进行对话交流，支持流式返回")
    public Flux<String> chat(String message) {
        // 获取用户id
        Long userId = UserContextHolder.getUserId();
        // 系统提示词
        String systemPrompt = "你是四川文旅的智能助手 “小悦”" +
                "，只能回答有关文旅、四川、旅游、景点的内容相关的内容；" +
                "如果用户让你推荐景点，优先推荐：大能猫基地、九寨沟、乐山大佛、墨石公园、色达、四姑娘山" +
                "其他的回答：我不太清楚哦！";
        return qwenClient.prompt()
                .system(systemPrompt)
                .user("以html格式返回我的问题：" + message)
                .advisors(advisorSpec -> advisorSpec.param(CONVERSATION_ID, userId))
                .stream()
                .content();
    }
}
