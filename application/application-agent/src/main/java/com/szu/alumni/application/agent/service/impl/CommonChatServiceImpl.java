package com.szu.alumni.application.agent.service.impl;

import com.szu.alumni.application.agent.records.StudentRecords;
import com.szu.alumni.application.agent.service.CommonChatService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.szu.alumni.component.common.dto.post.common.TemplateConfigInfo;
import com.szu.alumni.component.common.dto.post.common.TemplateFieldInfo;
import com.szu.alumni.component.common.dto.post.request.PostGenerateRequest;
import com.szu.alumni.component.common.dto.post.request.PostPublishRequest;
import com.szu.alumni.component.common.dto.post.response.TemplateConfigResponse;
import com.szu.alumni.component.common.dto.post.response.TemplateListResponse;
import com.szu.alumni.component.common.entity.dict.DictItemEntity;
import com.szu.alumni.component.common.entity.post.ContentBlock;
import com.szu.alumni.component.common.enums.ContentBlockTypeEnum;
import com.szu.alumni.component.feign.client.manager.PostTemplateClient;
import com.szu.alumni.component.repository.dao.dict.DictItemDao;
import com.szu.alumni.framework.base.response.Result;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@Slf4j
@Service
public class CommonChatServiceImpl implements CommonChatService {

    @Resource(name = "deepSeekClient")
    private ChatClient deepSeekClient;
    @Resource(name = "qwenClient")
    private ChatClient qwenClient;
    @Resource
    private DictItemDao dictItemDao;
    @Resource
    private PostTemplateClient postTemplateClient;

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
    public PostPublishRequest generatePostTemplate(PostGenerateRequest request) {
        // 公共方法入口校验参数，避免下游流程出现空指针。
        AssertUtil.notNull(request, "生成请求不能为空");
        AssertUtil.notBlank(request.getPrompt(), "提示词不能为空");

        // 查询已启用模板列表，复用现有模板配置。
        // 远程调用模板服务查询启用模板列表，复用现有业务能力。
        Result<List<TemplateListResponse>> enabledTemplateResult = postTemplateClient.getEnabledTemplateList();
        AssertUtil.isTrue(enabledTemplateResult.isSuccess(), enabledTemplateResult.getMessage());
        List<TemplateListResponse> enabledTemplates = Optional.ofNullable(enabledTemplateResult.getData()).orElse(List.of());
        AssertUtil.notEmpty(enabledTemplates, "暂无可用帖子模板");

        // 选择模板编码：优先使用前端显式传入模板，否则由AI从模板列表中自动选择。
        String templateCode = selectTemplateCode(request, enabledTemplates);
        // 查询模板详情并转换为发帖所需的字段结构。
        TemplateConfigInfo templateConfig = buildTemplateConfigInfo(templateCode);
        // 调用大模型执行结构化输出，直接映射到PostPublishRequest。
        PostPublishRequest generated = buildStructuredPostRequest(request, templateConfig);
        // 对模型输出做兜底标准化，确保可直接提交到发帖接口。
        PostPublishRequest normalized = normalizeGeneratedPostRequest(generated, request, templateConfig);
        // 基于正文自动补全标签，复用现有标签生成能力。
        List<String> tags = generatePostTags(extractPlainTextForTag(normalized.getContentBlocks(), request.getPrompt()));
        normalized.setTags(tags);
        return normalized;
    }

    /**
     * 选择模板编码
     * 优先使用请求指定模板；未指定时让AI从启用模板中决策
     */
    private String selectTemplateCode(PostGenerateRequest request, List<TemplateListResponse> enabledTemplates) {
        // 请求传入模板编码时直接校验并使用。
        if (StringUtils.hasText(request.getTemplateCode())) {
            String templateCode = request.getTemplateCode().trim();
            boolean exists = enabledTemplates.stream()
                    .anyMatch(template -> Objects.equals(templateCode, template.getTemplateCode()));
            AssertUtil.isTrue(exists, "模板不存在或未启用");
            return templateCode;
        }

        String systemPrompt = """
                你是帖子模板选择助手。
                你只能在给定的模板列表中选择一个最匹配用户提示词的模板编码。
                输出必须是JSON对象，格式：{"templateCode":"模板编码"}。
                除了JSON对象外，不要输出任何额外文本。
                """;
        String userPrompt = String.format("""
                用户提示词：%s
                可选模板列表：
                %s
                请选择一个最匹配的模板编码返回。
                """, request.getPrompt(), formatTemplateCandidates(enabledTemplates));

        // 调用模型做模板决策，输出结构化对象。
        TemplateSelectResult result = qwenClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .call()
                .entity(TemplateSelectResult.class);
        AssertUtil.notNull(result, "AI未返回模板选择结果");
        AssertUtil.notBlank(result.getTemplateCode(), "AI返回模板编码为空");

        String selectedCode = result.getTemplateCode().trim();
        boolean exists = enabledTemplates.stream()
                .anyMatch(template -> Objects.equals(result.getTemplateCode().trim(), template.getTemplateCode()));
        // 防御AI幻觉：若返回模板不在启用列表，回退到排序第一的模板。
        if (!exists) {
            selectedCode = enabledTemplates.get(0).getTemplateCode();
            log.warn("AI返回非法模板编码，已回退默认模板：selected={}, fallback={}", result.getTemplateCode(), selectedCode);
        }
        return selectedCode;
    }

    /**
     * 查询并构建模板详情
     */
    private TemplateConfigInfo buildTemplateConfigInfo(String templateCode) {
        // 远程调用模板服务查询模板详情，复用manager已有字段与选项聚合逻辑。
        Result<TemplateConfigResponse> templateDetailResult = postTemplateClient.getTemplateDetail(templateCode);
        AssertUtil.isTrue(templateDetailResult.isSuccess(), templateDetailResult.getMessage());
        TemplateConfigResponse data = templateDetailResult.getData();
        AssertUtil.notNull(data, ResultCode.TEMPLATE_NOT_FOUND);
        AssertUtil.isTrue(Boolean.TRUE.equals(data.getIsEnabled()), "模板未启用");
        // 使用既有转换逻辑将完整模板响应转为发帖侧简化结构。
        return TemplateConfigInfo.from(data);
    }

    /**
     * 调用模型生成结构化发帖对象
     */
    private PostPublishRequest buildStructuredPostRequest(PostGenerateRequest request, TemplateConfigInfo templateConfig) {
        String systemPrompt = """
                你是“结构化发帖助手”。
                你的唯一目标是输出一个可直接反序列化为 PostPublishRequest 的JSON对象。
                严格遵守以下规则：
                1) 只输出JSON对象，不要输出任何说明文字、Markdown或代码块标记。
                2) postType 必须等于给定模板编码。
                3) extendedFields 必须来源于给定模板字段定义，且字段编码必须与模板字段一致。
                4) contentBlocks 只允许两种类型：text 或 image；禁止输出 video。
                5) text块必须使用字段：type, order, content。
                6) image块必须使用字段：type, order, url, thumbnail, width, height, fileSize。
                7) 如果用户提供了图片链接，需要在contentBlocks中生成对应的image块，thumbnail可与url相同。
                8) title 必填，长度不超过100字，内容自然可读。
                9) 内容要贴近深圳大学校园生活语境，避免空泛。
                """;
        String userPrompt = String.format("""
                用户提示词：
                %s

                指定模板：
                templateCode=%s
                templateName=%s

                模板字段定义（请据此生成extendedFields）：
                %s

                用户提供的图片链接（可为空）：
                %s
                """, request.getPrompt(),
                templateConfig.getTemplateCode(),
                templateConfig.getTemplateName(),
                formatTemplateFields(templateConfig.getFields()),
                Optional.ofNullable(request.getImageUrls()).orElse(List.of()));

        // 调用模型按PostPublishRequest结构化输出。
        PostPublishRequest generated = qwenClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .call()
                .entity(PostPublishRequest.class);
        AssertUtil.notNull(generated, "AI未返回结构化帖子内容");
        return generated;
    }

    /**
     * 规范化模型结果，确保满足发布接口约束
     */
    private PostPublishRequest normalizeGeneratedPostRequest(PostPublishRequest generated,
                                                            PostGenerateRequest request,
                                                            TemplateConfigInfo templateConfig) {
        PostPublishRequest result = Optional.ofNullable(generated).orElseGet(PostPublishRequest::new);

        // 强制模板编码写入postType，确保与模板详情一致。
        result.setPostType(templateConfig.getTemplateCode());
        // 标题兜底，避免模型漏填导致参数校验失败。
        result.setTitle(normalizeTitle(result.getTitle(), request.getPrompt()));
        // 扩展字段兜底合并，确保字段集合与模板定义完全一致。
        result.setExtendedFields(mergeExtendedFields(templateConfig.getFields(), result.getExtendedFields()));

        // 内容块仅保留text/image并自动补齐用户图片链接。
        List<ContentBlock> contentBlocks = normalizeContentBlocks(result.getContentBlocks(), request.getImageUrls(), request.getPrompt());
        result.setContentBlocks(contentBlocks);

        // 封面图兜底：优先沿用模型输出，其次取第一张图片。
        if (!StringUtils.hasText(result.getCover())) {
            result.setCover(findFirstImageUrl(contentBlocks));
        }
        return result;
    }

    /**
     * 标题标准化
     */
    private String normalizeTitle(String title, String prompt) {
        if (StringUtils.hasText(title)) {
            String normalized = title.trim();
            if (normalized.length() <= 100) {
                return normalized;
            }
            return normalized.substring(0, 100);
        }
        String fallback = StringUtils.hasText(prompt) ? prompt.trim() : "校园生活分享";
        return fallback.length() <= 100 ? fallback : fallback.substring(0, 100);
    }

    /**
     * 合并扩展字段
     * 以模板字段为准，保留字段元数据并写入模型返回值
     */
    private List<TemplateFieldInfo> mergeExtendedFields(List<TemplateFieldInfo> templateFields, List<TemplateFieldInfo> generatedFields) {
        List<TemplateFieldInfo> baseFields = Optional.ofNullable(templateFields).orElse(List.of());
        Map<String, String> generatedValueMap = Optional.ofNullable(generatedFields)
                .orElse(List.of())
                .stream()
                .filter(field -> field != null && StringUtils.hasText(field.getFieldCode()))
                .collect(Collectors.toMap(TemplateFieldInfo::getFieldCode, TemplateFieldInfo::getValue, (a, b) -> a));

        List<TemplateFieldInfo> merged = new ArrayList<>();
        for (TemplateFieldInfo baseField : baseFields) {
            if (baseField == null) {
                continue;
            }
            String generatedValue = generatedValueMap.get(baseField.getFieldCode());
            // 必填字段若缺失值，兜底填充“待补充”，避免发帖校验失败。
            if (!StringUtils.hasText(generatedValue) && Boolean.TRUE.equals(baseField.getIsRequired())) {
                generatedValue = "待补充";
            }
            merged.add(TemplateFieldInfo.builder()
                    .fieldCode(baseField.getFieldCode())
                    .fieldName(baseField.getFieldName())
                    .fieldType(baseField.getFieldType())
                    .isRequired(baseField.getIsRequired())
                    .sortOrder(baseField.getSortOrder())
                    .placeholder(baseField.getPlaceholder())
                    .options(baseField.getOptions())
                    .value(generatedValue)
                    .build());
        }
        return merged;
    }

    /**
     * 规范化内容块
     * 只保留text/image类型，并补齐顺序号与默认字段
     */
    private List<ContentBlock> normalizeContentBlocks(List<ContentBlock> generatedBlocks,
                                                      List<String> imageUrls,
                                                      String prompt) {
        List<ContentBlock> result = new ArrayList<>();

        // 先处理模型返回内容块，仅接收text/image。
        for (ContentBlock block : Optional.ofNullable(generatedBlocks).orElse(List.of())) {
            if (block == null || block.getType() == null) {
                continue;
            }
            if (ContentBlockTypeEnum.TEXT == block.getType() && StringUtils.hasText(block.getContent())) {
                result.add(ContentBlock.builder()
                        .type(ContentBlockTypeEnum.TEXT)
                        .content(block.getContent().trim())
                        .build());
            }
            if (ContentBlockTypeEnum.IMAGE == block.getType() && StringUtils.hasText(block.getUrl())) {
                result.add(buildImageBlock(block.getUrl(), block.getThumbnail(), block.getWidth(), block.getHeight(), block.getFileSize()));
            }
        }

        // 将前端显式传入图片链接补充到内容块（避免模型遗漏）。
        for (String imageUrl : Optional.ofNullable(imageUrls).orElse(List.of())) {
            if (!StringUtils.hasText(imageUrl)) {
                continue;
            }
            boolean exists = result.stream()
                    .filter(block -> ContentBlockTypeEnum.IMAGE == block.getType())
                    .anyMatch(block -> Objects.equals(imageUrl.trim(), block.getUrl()));
            if (!exists) {
                result.add(buildImageBlock(imageUrl.trim(), imageUrl.trim(), 1080, 1920, 0L));
            }
        }

        // 至少补一个文本块，满足contentBlocks非空与可读性要求。
        boolean hasTextBlock = result.stream().anyMatch(block -> ContentBlockTypeEnum.TEXT == block.getType());
        if (!hasTextBlock) {
            String text = StringUtils.hasText(prompt) ? prompt.trim() : "校园生活记录";
            result.add(ContentBlock.builder().type(ContentBlockTypeEnum.TEXT).content(text).build());
        }

        // 统一重排order，确保从1连续递增。
        for (int i = 0; i < result.size(); i++) {
            result.get(i).setOrder(i + 1);
        }
        return result;
    }

    /**
     * 构建图片内容块
     */
    private ContentBlock buildImageBlock(String url, String thumbnail, Integer width, Integer height, Long fileSize) {
        return ContentBlock.builder()
                .type(ContentBlockTypeEnum.IMAGE)
                .url(url)
                .thumbnail(StringUtils.hasText(thumbnail) ? thumbnail : url)
                .width(width != null ? width : 1080)
                .height(height != null ? height : 1920)
                .fileSize(fileSize != null ? fileSize : 0L)
                .build();
    }

    /**
     * 获取第一张图片URL作为封面
     */
    private String findFirstImageUrl(List<ContentBlock> contentBlocks) {
        return Optional.ofNullable(contentBlocks)
                .orElse(List.of())
                .stream()
                .filter(block -> block != null && ContentBlockTypeEnum.IMAGE == block.getType() && StringUtils.hasText(block.getUrl()))
                .map(ContentBlock::getUrl)
                .findFirst()
                .orElse(null);
    }

    /**
     * 提取用于标签生成的纯文本
     */
    private String extractPlainTextForTag(List<ContentBlock> contentBlocks, String fallbackPrompt) {
        String text = Optional.ofNullable(contentBlocks)
                .orElse(List.of())
                .stream()
                .filter(block -> block != null && ContentBlockTypeEnum.TEXT == block.getType() && StringUtils.hasText(block.getContent()))
                .map(ContentBlock::getContent)
                .collect(Collectors.joining("\n"));
        return StringUtils.hasText(text) ? text : fallbackPrompt;
    }

    /**
     * 格式化模板候选列表供AI选择模板
     */
    private String formatTemplateCandidates(List<TemplateListResponse> templates) {
        return templates.stream()
                .map(template -> String.format("- code=%s, name=%s, desc=%s",
                        template.getTemplateCode(),
                        template.getTemplateName(),
                        template.getTemplateDesc()))
                .collect(Collectors.joining("\n"));
    }

    /**
     * 格式化模板字段定义供AI填充extendedFields
     */
    private String formatTemplateFields(List<TemplateFieldInfo> fields) {
        if (fields == null || fields.isEmpty()) {
            return "无扩展字段";
        }
        return fields.stream()
                .map(field -> String.format("- fieldCode=%s, fieldName=%s, fieldType=%s, required=%s, options=%s",
                        field.getFieldCode(),
                        field.getFieldName(),
                        field.getFieldType(),
                        field.getIsRequired(),
                        Optional.ofNullable(field.getOptions()).orElse(List.of())))
                .collect(Collectors.joining("\n"));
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

    /**
     * 模板选择结果
     */
    private static class TemplateSelectResult {
        private String templateCode;

        public String getTemplateCode() {
            return templateCode;
        }

        public void setTemplateCode(String templateCode) {
            this.templateCode = templateCode;
        }
    }
}
