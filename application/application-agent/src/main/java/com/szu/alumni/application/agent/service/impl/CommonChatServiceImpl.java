package com.szu.alumni.application.agent.service.impl;

import com.szu.alumni.application.agent.records.StudentRecords;
import com.szu.alumni.application.agent.service.CommonChatService;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.Map;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@Service
public class CommonChatServiceImpl implements CommonChatService {

    @Resource(name = "deepSeekClient")
    private ChatClient deepSeekClient;
    @Resource(name = "qwenClient")
    private ChatClient qwenClient;

    @Override
    public Flux<String> chat(String msg) {
        // 获取用户id
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        // 系统提示词
        String systemPrompt = "你是深圳大学校友录的智能助手 “荔宝”" +
                "，只能回答有关深圳大学或者社区活动，生活帖子相关的内容；" +
                "其他的回答：我不太清楚哦！";
        return qwenClient.prompt()
                .system(systemPrompt)
                .user(msg)
                .advisors(advisorSpec -> advisorSpec.param(CONVERSATION_ID, userId))
                .stream()
                .content();
    }

    @Override
    public Flux<String> generatePostTemplate(String topic) {
        PromptTemplate template = new PromptTemplate("以{outputFormat}格式写一篇关于{topic}的生活帖子，字数为{wordCount}字。");
        Map<String, Object> map = Map.of("topic", topic, "outputFormat", "html格式", "wordCount", "300");
        Prompt prompt = template.create(map);
        return qwenClient.prompt(prompt).stream().content();
    }

    @Override
    public StudentRecords formatOutput(String name, String email) {
        // 模板
        String template = "我是{name}，大学是软件工程专业的，我的邮箱是{email}";
        // 替换模板变量
        Map<String, Object> map = Map.of("name", name, "email", email);
        return qwenClient.prompt()
                .user(promptUserSpec -> promptUserSpec.text(template).params(map))
                .call()
                .entity(StudentRecords.class);// 将模型生成的内容转为对象
    }
}
