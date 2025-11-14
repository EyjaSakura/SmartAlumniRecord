package com.szu.alumni.application.agent.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingResponse;

import java.util.List;

/**
 * 向量化服务
 */
public interface EmbeddingService {

    <T> EmbeddingResponse embedding(T data);

    <T> void addEmbedding(T data);

    List<Document> searchEmbedding(String msg);
}
