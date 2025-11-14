package com.szu.alumni.application.agent.controller;

import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingOptions;
import jakarta.annotation.Resource;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 向量化控制器
 */
@RestController
public class EmbeddingController {
    @Resource
    private EmbeddingModel embeddingModel;
    @Resource
    private VectorStore vectorStore;

    /**
     * 获取向量: 文字-->浮点数数组
     */
    @GetMapping("/embedding")
    public EmbeddingResponse embedding(String msg) {
        DashScopeEmbeddingOptions build = DashScopeEmbeddingOptions.builder().withModel("text-embedding-v4").build();
        // null是全局配置文件中配置了,如果不想使用全局的，就使用上面的这行代码
        return embeddingModel.call(new EmbeddingRequest(List.of(msg), null));
    }

    /**
     * 加入向量到向量数据库
     */
    @GetMapping("/addEmbedding")
    public String addEmbedding() {
        List<Document> documents = List.of(
                new Document("1"),
                new Document("2")
        );
        vectorStore.add(documents);
        return "success";
    }

    /**
     * 搜索向量
     */
    @GetMapping("/searchEmbedding")
    public List<Document> searchEmbedding(String msg) {
        SearchRequest searchRequest = SearchRequest.builder()
                .query(msg)
                .topK(2)
                .build();
        return vectorStore.similaritySearch(searchRequest);
    }
}
