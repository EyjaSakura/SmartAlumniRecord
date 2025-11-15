package com.szu.alumni.application.agent.service;

import com.szu.alumni.application.agent.records.StudentRecords;
import org.apache.poi.ss.formula.functions.T;
import reactor.core.publisher.Flux;

/**
 * 通用对话服务
 */
public interface CommonChatService {
    /**
     * 通用对话
     */
    Flux<String> chat(String msg);

    /**
     * 生成帖子模板
     */
    Flux<String> generatePostTemplate(String topic);

    /**
     * 格式化输出
     */
    StudentRecords formatOutput(String name, String email);
}
