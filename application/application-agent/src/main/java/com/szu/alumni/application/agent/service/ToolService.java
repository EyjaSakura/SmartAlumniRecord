package com.szu.alumni.application.agent.service;

import reactor.core.publisher.Flux;

/**
 * 工具服务接口
 */
public interface ToolService {

    Flux<String> chat(String msg);
}
