package com.szu.alumni.application.community.controller.post;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.szu.alumni.application.community.service.post.PostModerationService;
import com.szu.alumni.application.community.service.post.PostService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.post.request.PostModerationQueryRequest;
import com.szu.alumni.component.common.dto.post.response.PostDetailResponse;
import com.szu.alumni.component.common.dto.post.response.PostResponse;
import com.szu.alumni.component.common.entity.post.PostReviewEntity;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
@RequirePermission("post:moderation")
public class PostModerationController {

    @Resource
    private PostModerationService postModerationService;
    @Resource
    private PostService postService;

    /**
     * 人工审核通过
     * 
     * @param postId 帖子ID
     * @param reason 通过原因
     * @return 操作结果
     */
    @PostMapping("/{postId}/approve")
    @RequirePermission("post:moderation:approve")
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
    @RequirePermission("post:moderation:block")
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
    
    /**
     * 分页查询帖子列表（审核管理）
     * 
     * @param request 查询条件（支持状态列表筛选）
     * @return 帖子列表（分页）
     */
    @PostMapping("/page")
    @RequirePermission("post:moderation:list")
    @Operation(summary = "分页查询帖子列表（审核）", description = "审核管理页面分页查询帖子，支持多种状态筛选")
    public Result<PageResult<PostResponse>> getPostList(@Valid @RequestBody PostModerationQueryRequest request) {
        log.debug("审核管理-查询帖子列表：pageNum={}, pageSize={}, statusList={}", 
                request.getPageNum(), request.getPageSize(), request.getPostStatusEnumList());
        
        // 使用请求中的状态列表，如果未指定则查询所有待审核的帖子
        List<PostStatusEnum> postStatusEnumList = ObjectUtils.isEmpty(request.getPostStatusEnumList()) ?
                List.of(PostStatusEnum.REVIEWING) : request.getPostStatusEnumList();

        PageResult<PostResponse> result = postService.getPostList(request, postStatusEnumList);
        
        return Result.success(result);
    }
    
    /**
     * 查询帖子详情（审核管理）
     * 
     * @param postId 帖子ID
     * @return 帖子详情（允许查询所有状态）
     */
    @GetMapping("/{postId}")
    @RequirePermission("post:moderation:detail")
    @Operation(summary = "查询帖子详情（审核）", description = "审核管理页面查询帖子详情，允许查询所有状态的帖子")
    public Result<PostDetailResponse> getPostDetail(
            @Parameter(description = "帖子ID", required = true) @PathVariable Long postId) {
        
        log.debug("审核管理-查询帖子详情：postId={}", postId);
        
        // 查询所有状态的帖子（审核管理需要看到所有状态）
        PostDetailResponse detail = postService.getPostDetail(postId, PostStatusEnum.getAllStatus());
        
        return Result.success(detail);
    }
    
    /**
     * 查询帖子的审核意见列表
     * 
     * @param postId 帖子ID
     * @return 审核意见列表（按时间升序，显示审核时间线）
     */
    @GetMapping("/{postId}/reviews")
    @RequirePermission("post:moderation:review")
    @Operation(summary = "查询审核意见", description = "查询指定帖子的所有审核意见，按时间顺序展示")
    public Result<List<PostReviewEntity>> getReviewOpinions(
            @Parameter(description = "帖子ID", required = true) @PathVariable Long postId) {
        
        log.info("查询帖子审核意见：postId={}", postId);
        
        // 调用服务查询审核意见列表
        List<PostReviewEntity> reviews = postModerationService.getReviewOpinions(postId);
        
        return Result.success(reviews);
    }
}

