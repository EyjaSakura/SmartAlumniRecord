package com.szu.alumni.application.agent.controller;

import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class RagController {

    @Resource(name = "qwenClient")
    private ChatClient qwenClient;

    @Autowired
    private RetrievalAugmentationAdvisor retrievalAugmentationAdvisor;

    @GetMapping("/rag")
    public Flux<String> rag(String msg) {
        String systemPrompt = "你是一个运维工程师,按照给出的编码给出对应故障解释,否则回复找不到信息。";
        return qwenClient.prompt()
                .system(systemPrompt)
                .user(msg)
                .advisors(retrievalAugmentationAdvisor)
                .stream()
                .content();
    }
}
