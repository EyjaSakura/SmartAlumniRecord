package com.szu.alumni.application.agent.service;

import reactor.core.publisher.Flux;

/**
 * Rag服务接口
 */
public interface RagService {
    /**
     * 检索相关文档并生成回答
     * @param msg
     * @return
     */
    Flux<String> chat(String msg);
}
