package com.szu.alumni.application.agent.controller;

import com.szu.alumni.application.agent.records.StudentRecords;
import com.szu.alumni.application.agent.service.*;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * 智能体控制器
 * 提供AI相关接口
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/agent")
@RequiredArgsConstructor
@Tag(name = "智能体管理", description = "AI智能体相关接口")
public class AgentController {
    
    private final CommonChatService commonChatService;
    private final ToolService toolService;
    private final RagService ragService;
    private final ImageModelService imageModelService;
    private final EmbeddingService embeddingService;

    // ========================= 通用对话服务接口 =========================

    /**
     * 通用对话
     * 与智能助手"荔宝"进行对话交流
     *
     * @param message 用户消息
     * @return 流式响应
     */
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "通用对话", description = "[agent:chat] 与智能助手进行对话交流，支持流式返回")
    public Flux<String> chat(
            @Parameter(description = "用户消息", required = true)
            @RequestParam @NotBlank(message = "消息不能为空") String message) {
        log.info("通用对话请求：message={}", message);
        return commonChatService.chat(message);
    }

    /**
     * 生成帖子模板
     * 根据主题生成生活帖子的内容模板
     *
     * @param topic 帖子主题
     * @return 流式响应
     */
    @PostMapping(value = "/post/generate", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "生成帖子模板", description = "[agent:post:generate] 根据主题生成生活帖子的内容模板")
    public Flux<String> generatePostTemplate(
            @Parameter(description = "帖子主题", required = true)
            @RequestParam @NotBlank(message = "主题不能为空") String topic) {
        log.info("生成帖子模板请求：topic={}", topic);
        return commonChatService.generatePostTemplate(topic);
    }

    /**
     * 格式化输出
     * 根据姓名和邮箱格式化输出学生信息
     *
     * @param name 姓名
     * @param email 邮箱
     * @return 学生记录
     */
    @PostMapping("/format")
    @Operation(summary = "格式化输出", description = "[agent:format] 格式化输出学生信息")
    public Result<StudentRecords> formatOutput(
            @Parameter(description = "姓名", required = true)
            @RequestParam @NotBlank(message = "姓名不能为空") String name,
            @Parameter(description = "邮箱", required = true)
            @RequestParam @NotBlank(message = "邮箱不能为空") String email) {
        log.info("格式化输出请求：name={}, email={}", name, email);
        StudentRecords result = commonChatService.formatOutput(name, email);
        return Result.success(result);
    }

    // ========================= 工具服务接口 =========================

    /**
     * 工具对话
     * 使用工具增强的对话能力
     *
     * @param message 用户消息
     * @return 流式响应
     */
    @PostMapping(value = "/tool/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "工具对话", description = "[agent:tool:chat] 使用工具增强的对话能力，支持流式返回")
    public Flux<String> toolChat(
            @Parameter(description = "用户消息", required = true)
            @RequestParam @NotBlank(message = "消息不能为空") String message) {
        log.info("工具对话请求：message={}", message);
        return toolService.chat(message);
    }

    // ========================= RAG服务接口 =========================

    /**
     * RAG对话
     * 检索增强生成对话，基于知识库检索相关文档并生成回答
     *
     * @param message 用户消息
     * @return 流式响应
     */
    @PostMapping(value = "/rag/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "RAG对话", description = "[agent:rag:chat] 检索增强生成对话，基于知识库生成回答")
    public Flux<String> ragChat(
            @Parameter(description = "用户消息", required = true)
            @RequestParam @NotBlank(message = "消息不能为空") String message) {
        log.info("RAG对话请求：message={}", message);
        return ragService.chat(message);
    }

    // ========================= 图片生成服务接口 =========================

    /**
     * 生成图片
     * 根据文本描述生成图片
     *
     * @param prompt 图片描述提示词
     * @return 图片URL
     */
    @PostMapping("/image/generate")
    @Operation(summary = "生成图片", description = "[agent:image:generate] 根据文本描述生成图片")
    public Result<String> generateImage(
            @Parameter(description = "图片描述提示词", required = true)
            @RequestParam @NotBlank(message = "提示词不能为空") String prompt) {
        log.info("生成图片请求：prompt={}", prompt);
        String imageUrl = imageModelService.generateImage(prompt);
        return Result.success("图片生成成功", imageUrl);
    }

    // ========================= 向量化服务接口 =========================

    /**
     * 向量化
     * 将数据转换为向量表示
     *
     * @param data 待向量化的数据
     * @return 向量化响应
     */
    @PostMapping("/embedding")
    @Operation(summary = "向量化", description = "[agent:embedding] 将数据转换为向量表示")
    public Result<EmbeddingResponse> embedding(
            @Parameter(description = "待向量化的数据", required = true)
            @RequestBody @NotBlank(message = "数据不能为空") String data) {
        log.info("向量化请求：data={}", data);
        EmbeddingResponse response = embeddingService.embedding(data);
        return Result.success(response);
    }

    /**
     * 添加向量
     * 将数据向量化并存储到向量数据库
     *
     * @param data 待添加的数据
     * @return 是否成功
     */
    @PostMapping("/embedding/add")
    @Operation(summary = "添加向量", description = "[agent:embedding:add] 将数据向量化并存储到向量数据库")
    public Result<Boolean> addEmbedding(
            @Parameter(description = "待添加的数据", required = true)
            @RequestBody @NotBlank(message = "数据不能为空") String data) {
        log.info("添加向量请求：data={}", data);
        embeddingService.addEmbedding(data);
        return Result.success("添加向量成功", true);
    }

    /**
     * 搜索向量
     * 在向量数据库中搜索相似文档
     *
     * @param query 搜索查询
     * @return 相似文档列表
     */
    @PostMapping("/embedding/search")
    @Operation(summary = "搜索向量", description = "[agent:embedding:search] 在向量数据库中搜索相似文档")
    public Result<List<Document>> searchEmbedding(
            @Parameter(description = "搜索查询", required = true)
            @RequestParam @NotBlank(message = "查询不能为空") String query) {
        log.info("搜索向量请求：query={}", query);
        List<Document> documents = embeddingService.searchEmbedding(query);
        return Result.success(documents);
    }

    /**
     * 删除向量
     * 清空向量数据库中的数据
     *
     * @return 是否成功
     */
    @DeleteMapping("/embedding")
    @Operation(summary = "删除向量", description = "[agent:embedding:delete] 清空向量数据库中的数据")
    public Result<Boolean> deleteEmbedding() {
        log.info("删除向量请求");
        embeddingService.deleteEmbedding();
        return Result.success("删除向量成功", true);
    }
}

