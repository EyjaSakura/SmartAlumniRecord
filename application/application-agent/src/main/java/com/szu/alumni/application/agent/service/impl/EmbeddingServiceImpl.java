package com.szu.alumni.application.agent.service.impl;

import com.szu.alumni.application.agent.service.EmbeddingService;
import com.szu.alumni.framework.base.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmbeddingServiceImpl implements EmbeddingService {

    private final EmbeddingModel embeddingModel;
    private final VectorStore vectorStore;
    @Override
    public <T> EmbeddingResponse embedding(T data) {
        String json = JsonUtil.toJson(data);
        return embeddingModel.call(new EmbeddingRequest(List.of(json), null));
    }

    @Override
    public <T> void addEmbedding(T data) {
        String json = JsonUtil.toJson(data);
        List<Document> documents = List.of(new Document(json));
        vectorStore.add(documents);
    }

    @Override
    public List<Document> searchEmbedding(String msg) {
        SearchRequest searchRequest = SearchRequest.builder()
                .query(msg)
                .topK(5)
                .build();
        return vectorStore.similaritySearch(searchRequest);
    }

    @Override
    public void deleteEmbedding() {
        // TODO: 删除向量
    }
}
