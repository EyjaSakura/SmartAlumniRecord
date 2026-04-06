package com.szu.alumni.application.agent.service;

import com.szu.alumni.application.agent.records.StudentRecords;
import com.szu.alumni.component.common.dto.post.request.PostGenerateRequest;
import com.szu.alumni.component.common.dto.post.request.PostPublishRequest;
import reactor.core.publisher.Flux;
import java.util.List;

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
    PostPublishRequest generatePostTemplate(PostGenerateRequest request);

    /**
     * 根据帖子内容生成标准标签列表
     */
    List<String> generatePostTags(String content);

    /**
     * 格式化输出
     */
    StudentRecords formatOutput(String name, String email);
}
