package com.szu.alumni.component.feign.client.agent;

import com.szu.alumni.framework.base.response.Result;
import jakarta.validation.constraints.NotBlank;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 向量化服务客户端
 * 用于调用agent服务的向量化相关接口
 * 
 * @author SmartAlumniRecord
 */
@FeignClient(
    name = "alumni-agent",
    path = "/agent/embedding",
    contextId = "embeddingClient"
)
public interface EmbeddingClient {

    /**
     * 向量化
     * 将数据转换为向量表示
     * 
     * @param data 待向量化的数据
     * @return 向量化响应
     */
    @PostMapping
    Result<EmbeddingResponse> embedding(@RequestBody @NotBlank(message = "数据不能为空") String data);

    /**
     * 文本转向量（float[]）
     * 返回纯 float[]，专供推荐系统使用，避免跨服务反序列化 EmbeddingResponse 复杂结构失败
     *
     * @param text 待向量化的文本
     * @return float[] 向量
     */
    @PostMapping("/vector")
    Result<float[]> embeddingVector(@RequestBody @NotBlank(message = "文本不能为空") String text);

    /**
     * 添加向量
     * 将数据向量化并存储到向量数据库
     * 
     * @param data 待添加的数据
     * @return 是否成功
     */
    @PostMapping("/add")
    Result<Boolean> addEmbedding(@RequestBody @NotBlank(message = "数据不能为空") String data);

    /**
     * 搜索向量
     * 在向量数据库中搜索相似文档
     * 
     * @param query 搜索查询
     * @return 相似文档列表
     */
    @PostMapping("/search")
    Result<List<Document>> searchEmbedding(@RequestParam("query") @NotBlank(message = "查询不能为空") String query);

    /**
     * 删除向量
     * 清空向量数据库中的数据
     * 
     * @return 是否成功
     */
    @DeleteMapping
    Result<Boolean> deleteEmbedding();
}

