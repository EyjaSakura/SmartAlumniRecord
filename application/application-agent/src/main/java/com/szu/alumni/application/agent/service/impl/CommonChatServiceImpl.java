package com.szu.alumni.application.agent.service.impl;

import com.szu.alumni.application.agent.records.StudentRecords;
import com.szu.alumni.application.agent.service.CommonChatService;
import com.szu.alumni.component.common.entity.dict.DictItemEntity;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.szu.alumni.component.repository.dao.dict.DictItemDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@Service
public class CommonChatServiceImpl implements CommonChatService {

    @Resource(name = "deepSeekClient")
    private ChatClient deepSeekClient;
    @Resource(name = "qwenClient")
    private ChatClient qwenClient;
    @Resource
    private DictItemDao dictItemDao;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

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

    /**
     * 根据帖子内容生成标准标签列表
     */
    @Override
    public List<String> generatePostTags(String content) {
        // 公共方法入口校验帖子内容，避免AI处理空文本。
        AssertUtil.notBlank(content, "帖子内容不能为空");
        // 调用字典DAO读取全部帖子标签候选项。
        List<String> tagCandidates = dictItemDao.getDictItemByDictType("post_tag")
                .stream()
                .map(DictItemEntity::getItemValue)
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .collect(Collectors.toList());
        // 校验候选标签集合，避免给AI传递无效上下文。
        AssertUtil.notEmpty(tagCandidates, "帖子标签字典未配置");

        String systemPrompt = """
                你是帖子标签标准化助手。
                你只能从给定的标签候选列表中挑选与帖子内容最相关的标签。
                输出必须是JSON数组，例如["校园活动","实习就业"]，不要输出任何额外文字。
                """;
        String userPrompt = String.format("""
                标签候选列表：%s
                帖子内容：%s
                请返回1~5个最相关标签，且每个标签必须来自候选列表。
                """, tagCandidates, content);

        // 调用AI模型根据“候选标签+帖子内容”生成标签结果。
        String aiContent = qwenClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .call()
                .content();

        // 解析AI返回内容并转为标准List<String>模型。
        List<String> modelTags = parseTagList(aiContent);
        return modelTags.stream()
                .filter(tagCandidates::contains)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 解析AI返回的JSON数组标签文本
     */
    private List<String> parseTagList(String aiContent) {
        // 对AI原始输出做空值保护，避免JSON解析异常。
        if (!StringUtils.hasText(aiContent)) {
            return Collections.emptyList();
        }
        // 清理可能的Markdown代码块标记，提升JSON解析成功率。
        String normalized = aiContent.replace("```json", "")
                .replace("```", "")
                .trim();
        try {
            // 使用Jackson将JSON数组转为List<String>。
            List<String> result = OBJECT_MAPPER.readValue(normalized, new TypeReference<List<String>>() {
            });
            return result == null ? Collections.emptyList() : result.stream()
                    .filter(StringUtils::hasText)
                    .map(String::trim)
                    .collect(Collectors.toList());
        } catch (Exception ex) {
            return Collections.emptyList();
        }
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
