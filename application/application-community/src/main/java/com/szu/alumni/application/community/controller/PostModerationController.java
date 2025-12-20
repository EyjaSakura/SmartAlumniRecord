package com.szu.alumni.application.community.controller;

import com.szu.alumni.application.community.service.PostModerationService;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 帖子审核控制器
 * 提供人工审核相关接口
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/community/posts/moderation")
@Tag(name = "帖子审核管理", description = "帖子人工审核相关接口")
public class PostModerationController {

    @Resource
    private PostModerationService postModerationService;

    /**
     * 人工审核通过
     * 
     * @param postId 帖子ID
     * @param reason 通过原因
     * @return 操作结果
     */
    @PostMapping("/{postId}/approve")
    @Operation(summary = "人工审核通过", description = "管理员人工审核通过帖子")
    public Result<String> manualApprove(
            @Parameter(description = "帖子ID", required = true) @PathVariable Long postId,
            @Parameter(description = "通过原因") @RequestParam(required = false) String reason) {
        
        // 获取当前操作员ID（实际应用中应该验证管理员权限）
        Long operatorId = UserContextHolder.getUserId();
        
        log.info("人工审核通过请求：帖子ID={}，操作员ID={}，原因={}", postId, operatorId, reason);
        
        // 执行人工审核通过
        postModerationService.manualApprove(postId, operatorId, reason);
        
        return Result.success("审核通过");
    }

    /**
     * 人工审核屏蔽
     * 
     * @param postId 帖子ID
     * @param reason 屏蔽原因
     * @return 操作结果
     */
    @PostMapping("/{postId}/block")
    @Operation(summary = "人工审核屏蔽", description = "管理员人工审核屏蔽帖子")
    public Result<String> manualBlock(
            @Parameter(description = "帖子ID", required = true) @PathVariable Long postId,
            @Parameter(description = "屏蔽原因", required = true) @RequestParam String reason) {
        
        // 获取当前操作员ID（实际应用中应该验证管理员权限）
        Long operatorId = UserContextHolder.getUserId();
        
        log.info("人工审核屏蔽请求：帖子ID={}，操作员ID={}，原因={}", postId, operatorId, reason);
        
        // 执行人工审核屏蔽
        postModerationService.manualBlock(postId, operatorId, reason);
        
        return Result.success("审核屏蔽");
    }
}

