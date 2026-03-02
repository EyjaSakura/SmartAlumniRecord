package com.szu.alumni.application.agent.controller;

import com.szu.alumni.application.agent.service.EmbeddingService;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 向量化控制器
 * 提供向量化相关接口
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/agent/embedding")
@RequiredArgsConstructor
@Tag(name = "向量化管理", description = "向量化服务相关接口")
public class EmbeddingController {
    
    // 注入向量化服务
    private final EmbeddingService embeddingService;

    /**
     * 向量化
     * 将数据转换为向量表示
     *
     * @param data 待向量化的数据
     * @return 向量化响应
     */
    @PostMapping
    @Operation(summary = "向量化", description = "[agent:embedding] 将数据转换为向量表示")
    public Result<EmbeddingResponse> embedding(
            @Parameter(description = "待向量化的数据", required = true)
            @RequestBody @NotBlank(message = "数据不能为空") String data) {
        // 记录向量化请求日志
        log.info("向量化请求：data={}", data);
        // 调用向量化服务进行数据向量化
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
    @PostMapping("/add")
    @Operation(summary = "添加向量", description = "[agent:embedding:add] 将数据向量化并存储到向量数据库")
    public Result<Boolean> addEmbedding(
            @Parameter(description = "待添加的数据", required = true)
            @RequestBody @NotBlank(message = "数据不能为空") String data) {
        // 记录添加向量请求日志
        log.info("添加向量请求：data={}", data);
        // 调用向量化服务添加向量数据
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
    @PostMapping("/search")
    @Operation(summary = "搜索向量", description = "[agent:embedding:search] 在向量数据库中搜索相似文档")
    public Result<List<Document>> searchEmbedding(
            @Parameter(description = "搜索查询", required = true)
            @RequestParam @NotBlank(message = "查询不能为空") String query) {
        // 记录搜索向量请求日志
        log.info("搜索向量请求：query={}", query);
        // 调用向量化服务搜索相似文档
        List<Document> documents = embeddingService.searchEmbedding(query);
        return Result.success(documents);
    }

    /**
     * 文本转向量（float[]）
     * 专供推荐系统使用，返回纯 float[] 避免 EmbeddingResponse 复杂结构的跨服务反序列化问题
     *
     * @param text 待向量化的文本
     * @return float[] 向量
     */
    @PostMapping("/vector")
    @Operation(summary = "文本转向量", description = "[agent:embedding:vector] 返回 float[] 向量，供推荐系统直接使用")
    public Result<float[]> embeddingToVector(
            @Parameter(description = "待向量化的文本", required = true)
            @RequestBody @NotBlank(message = "文本不能为空") String text) {
        log.info("文本转向量请求（推荐系统）：text length={}", text.length());
        EmbeddingResponse response = embeddingService.embedding(text);

        if (response == null || response.getResults() == null || response.getResults().isEmpty()) {
            log.error("向量化返回结果为空");
            return Result.fail("向量化失败");
        }

        // 直接返回 float[]，跨服务反序列化简单可靠
        float[] vector = response.getResults().get(0).getOutput();
        return Result.success(vector);
    }

    /**
     * 删除向量
     * 清空向量数据库中的数据
     *
     * @return 是否成功
     */
    @DeleteMapping
    @Operation(summary = "删除向量", description = "[agent:embedding:delete] 清空向量数据库中的数据")
    public Result<Boolean> deleteEmbedding() {
        // 记录删除向量请求日志
        log.info("删除向量请求");
        // 调用向量化服务删除所有向量数据
        embeddingService.deleteEmbedding();
        return Result.success("删除向量成功", true);
    }
}

