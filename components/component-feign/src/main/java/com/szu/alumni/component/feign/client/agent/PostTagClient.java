package com.szu.alumni.component.feign.client.agent;

import com.szu.alumni.framework.base.response.Result;
import jakarta.validation.constraints.NotBlank;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 帖子标签服务客户端
 * 用于调用 agent 服务生成标准帖子标签
 *
 * @author SmartAlumniRecord
 */
@FeignClient(
        name = "alumni-agent",
        path = "/agent",
        contextId = "postTagClient"
)
public interface PostTagClient {

    /**
     * 根据帖子内容生成标准标签
     *
     * @param content 帖子内容
     * @return 标签列表
     */
    @PostMapping("/post/tags/generate")
    Result<List<String>> generatePostTags(@RequestParam("content") @NotBlank(message = "帖子内容不能为空") String content);
}

