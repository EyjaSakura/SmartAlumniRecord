package com.szu.alumni.application.agent.controller;

import com.szu.alumni.application.agent.records.StudentRecords;
import com.szu.alumni.application.agent.service.*;
import com.szu.alumni.component.common.dto.post.request.PostGenerateRequest;
import com.szu.alumni.component.common.dto.post.request.PostPublishRequest;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
     * 根据提示词生成可直接发布的结构化帖子请求
     *
     * @param request AI生成帖子请求
     * @return 结构化发帖请求
     */
    @PostMapping("/post/generate")
    @Operation(summary = "生成结构化帖子", description = "[agent:post:generate] 根据提示词生成PostPublishRequest结构化结果")
    public Result<PostPublishRequest> generatePostTemplate(
            @Parameter(description = "AI生成帖子请求", required = true)
            @Valid @RequestBody PostGenerateRequest request) {
        log.info("生成结构化帖子请求：prompt={}, templateCode={}", request.getPrompt(), request.getTemplateCode());
        // 调用通用对话服务，生成可直接发布的结构化帖子内容。
        PostPublishRequest result = commonChatService.generatePostTemplate(request);
        // 返回成功响应。
        return Result.success(result);
    }

    /**
     * 生成帖子标签
     * 根据帖子内容提示词生成标准标签列表
     *
     * @param content 帖子内容提示词
     * @return 标准标签列表
     */
    @PostMapping("/post/tags/generate")
    @Operation(summary = "生成帖子标签", description = "[agent:post:tags:generate] 根据帖子内容提示词生成标准标签列表")
    public Result<List<String>> generatePostTags(
            @Parameter(description = "帖子内容提示词", required = true)
            @RequestParam @NotBlank(message = "帖子内容不能为空") String content) {
        log.info("生成帖子标签请求：content={}", content);
        // 调用通用对话服务，生成标准帖子标签列表。
        List<String> tags = commonChatService.generatePostTags(content);
        return Result.success(tags);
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
}

