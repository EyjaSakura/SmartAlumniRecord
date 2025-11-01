package com.szu.alumni.application.agent.controller;

import com.szu.alumni.application.agent.service.AgentService;
import com.szu.alumni.application.agent.service.impl.AgentServiceImpl;
import com.szu.alumni.framework.base.response.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * AI控制器
 * 提供AI相关接口
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/agent")
@RequiredArgsConstructor
public class AgentController {

    private final AgentService agentService;

    /**
     * AI对话接口
     *
     * @param prompt 用户输入
     * @return AI响应
     */
    @PostMapping("/chat")
    public Result<String> chat(@RequestParam String prompt) {
        log.info("AI对话请求：prompt={}", prompt);
        // 调用AI服务进行对话
        String response = agentService.chat(prompt);
        // 返回成功响应
        return Result.success(response);
    }

    /**
     * 测试接口
     *
     * @return 测试消息
     */
    @GetMapping("/test")
    public Result<String> test() {
        return Result.success("AI服务正常运行！");
    }
}

