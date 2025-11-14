package com.szu.alumni.application.agent.controller;

import com.szu.alumni.application.agent.records.StudentRecords;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@RestController
public class StreamChatController {

    @Resource(name = "deepSeek")
    private ChatModel deepSeek;
    @Resource(name = "qwen")
    private ChatModel qwen;

    @Resource(name = "deepSeekClient")
    private ChatClient deepSeekClient;
    @Resource(name = "qwenClient")
    private ChatClient qwenClient;

    /**
     * 调用deepSeek模型进行流式响应
     * 访问方式：http://localhost:8080/stream/deepseek?msg=你的问题
     */
    @GetMapping(value = "/stream/deepseek", produces = "text/plain;charset=UTF-8")
    public Flux<String> streamDeepSeek(@RequestParam String msg) {
        return deepSeekClient
                .prompt()
                .system("你是一个美食助手，只能回答美食的相关问题，其他问题回复我不知道")
                .user(msg)
                .stream()
                .content();
    }

    /**
     * 调用qwen模型进行流式响应
     * 访问方式：http://localhost:8080/stream/qwen?msg=你的问题
     */
    @GetMapping(value = "/stream/qwen", produces = "text/plain;charset=UTF-8")
    public Flux<String> streamQwen(@RequestParam String msg) {
        // 使用ChatClient进行流式调用
        return qwenClient.prompt(msg).stream().content();
    }

    /**
     * 提示词模板调用
     */
    @GetMapping(value = "/stream/qwen/template")
    public Flux<String> streamQwenTemplate(String topic, String outputFormat, String wordCount) {
        PromptTemplate template = new PromptTemplate("以{outputFormat}格式写一篇关于{topic}的文章，字数为{wordCount}字。");
        Map<String, Object> map = Map.of("topic", topic, "outputFormat", outputFormat, "wordCount", wordCount);
        Prompt prompt = template.create(map);
        return qwenClient.prompt(prompt).stream().content();
    }

    /**
     * 通过文件创建提示词
     */
    @Value("classpath:/template/test.txt")
    private org.springframework.core.io.Resource resource;
    @GetMapping(value = "/stream/qwen/file")
    public Flux<String> streamQwenFile(String topic, String outputFormat, String wordCount) {
        PromptTemplate template = new PromptTemplate(resource);
        Map<String, Object> map = Map.of("topic", topic, "outputFormat", outputFormat, "wordCount", wordCount);
        Prompt prompt = template.create(map);
        return qwenClient.prompt(prompt).stream().content();
    }

    /**
     * 基于模板的对话接口：通过系统角色和用户问题生成回答
     * @param sysTopic 系统角色主题（如"Java编程"、"前端开发"）
     * @param userTopic 用户要询问的具体问题
     * @return 模型生成的回答内容
     */
    @GetMapping("/prompttemplate/chat3")
    public Flux<String> chat3(@RequestParam String sysTopic, @RequestParam String userTopic) {
        // 1. 定义系统角色模板（告诉AI扮演什么角色）
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate("你是{systemTopic}领域的专业助手，只回答与{systemTopic}相关的问题，回答需简洁准确。");
        // 替换模板变量，生成系统消息 用传入的sysTopic替换{systemTopic}
        Message sysMessage = systemPromptTemplate.createMessage(Map.of("systemTopic", sysTopic));
        // 2. 定义用户问题模板（用户要问的内容）
        PromptTemplate userPromptTemplate = new PromptTemplate("请详细解释一下{userTopic}，包括核心概念和实际应用场景。");
        // 替换模板变量，生成用户消息
        Message userMessage = userPromptTemplate.createMessage(Map.of("userTopic", userTopic));
        // 3. 组合系统消息和用户消息，生成完整Prompt
        Prompt prompt = new Prompt(List.of(sysMessage, userMessage));
        // 4. 调用大语言模型客户端，获取回答
        return qwenClient.prompt(prompt).stream().content();
    }

    /**
     * 格式化输出
     */
    @GetMapping("/prompttemplate/chat4")
    public StudentRecords chat4(String name, String email) {
        // 模板
        String template = "我是{name}，大学是软件工程专业的，我的邮箱是{email}";
        // 替换模板变量
        Map<String, Object> map = Map.of("name", name, "email", email);
        return qwenClient.prompt()
                .user(promptUserSpec -> promptUserSpec.text(template).params(map))
                .call()
                .entity(StudentRecords.class);// 将模型生成的内容转为对象
    }

    /**
     * 带记忆的对话
     */
    @GetMapping("/prompttemplate/chat5")
    public String chat5(String msg, String userId) {
        return qwenClient.prompt(msg)
                .advisors(advisorSpec -> advisorSpec.param(CONVERSATION_ID, userId))
                .call()
                .content();
    }
}