package com.szu.alumni.application.agent.service.impl;

import com.szu.alumni.application.agent.service.RagService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
public class RagServiceImpl implements RagService {

    @Resource(name = "qwenClient")
    private ChatClient qwenClient;
    private final RetrievalAugmentationAdvisor retrievalAugmentationAdvisor;

    @Override
    public Flux<String> chat(String msg) {
        String systemPrompt = "你是一个运维工程师,按照给出的编码给出对应故障解释,否则回复找不到信息。";
        return qwenClient.prompt()
                .system(systemPrompt)
                .user(msg)
                .advisors(retrievalAugmentationAdvisor)
                .stream()
                .content();
    }
}
