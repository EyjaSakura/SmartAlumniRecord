package com.szu.alumni.application.agent.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingResponse;

import java.util.List;

/**
 * 向量化服务
 */
public interface EmbeddingService {

    /**
     * 向量化
     * @param data
     * @return
     * @param <T>
     */
    <T> EmbeddingResponse embedding(T data);

    /**
     * 添加向量
     * @param data
     * @param <T>
     */
    <T> void addEmbedding(T data);

    /**
     * 搜索向量
     * @param msg
     * @return
     */
    List<Document> searchEmbedding(String msg);

    /**
     * 删除向量
     */
    void deleteEmbedding();
}
