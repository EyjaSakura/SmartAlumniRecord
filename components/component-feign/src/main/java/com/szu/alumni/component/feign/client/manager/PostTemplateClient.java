package com.szu.alumni.component.feign.client.manager;

import com.szu.alumni.component.common.dto.post.response.TemplateConfigResponse;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 帖子模板Feign客户端
 * 用于远程调用manager服务的模板接口
 * 
 * @author SmartAlumniRecord
 */
@FeignClient(
        name = "alumni-manager",
        path = "/manager/templates",
        contextId = "postTemplateClient"
)
public interface PostTemplateClient {

    /**
     * 获取模板详情（完整信息，管理端使用）
     * 
     * @param templateCode 模板编码
     * @return 模板配置详情
     */
    @GetMapping("/{templateCode}")
    @Operation(summary = "获取模板详情", description = "获取模板详情，包含字段配置和选项")
    Result<TemplateConfigResponse> getTemplateDetail(@PathVariable("templateCode") String templateCode);
}
