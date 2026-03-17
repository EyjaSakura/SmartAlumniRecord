package com.szu.alumni.application.community.controller.feedback;

import com.szu.alumni.application.community.service.feedback.FeedbackService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.feedback.request.FeedbackPageRequest;
import com.szu.alumni.component.common.dto.feedback.request.SubmitFeedbackRequest;
import com.szu.alumni.component.common.dto.feedback.response.FeedbackResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 用户反馈控制器
 * 提供用户反馈的提交、查询、处理等功能
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/community/feedback")
@RequiredArgsConstructor
@Tag(name = "用户反馈管理", description = "用户反馈相关接口")
public class FeedbackController {

    private final FeedbackService feedbackService;

    /**
     * 提交用户反馈
     *
     * @param request 反馈提交请求
     * @return 反馈 ID
     */
    @PostMapping
    @Operation(summary = "提交用户反馈", description = "用户提交问题反馈或建议，支持匿名提交")
    public Result<Long> submitFeedback(@Valid @RequestBody SubmitFeedbackRequest request) {
        log.info("提交用户反馈请求：type={}, contact={}",
                request.getType(), request.getContact());

        Long feedbackId = feedbackService.submitFeedback(request);

        return Result.success("反馈提交成功", feedbackId);
    }

    /**
     * 分页查询我的反馈列表
     *
     * @param request 查询请求
     * @return 反馈列表（分页）
     */
    @PostMapping("/my/list")
    @Operation(summary = "查询我的反馈列表", description = "分页查询当前用户提交的反馈列表，只传页码")
    public Result<PageResult<FeedbackResponse>> getMyFeedbackList(
            @Valid @RequestBody FeedbackPageRequest request) {
        log.debug("查询我的反馈列表：current={}, size={}",
                request.getCurrent(), request.getSize());

        PageResult<FeedbackResponse> result = feedbackService.getMyFeedbackList(request);

        return Result.success(result);
    }

    /**
     * 管理员分页查询所有反馈
     *
     * @param request 查询请求
     * @return 反馈列表（分页）
     */
    @PostMapping("/admin/list")
    @RequirePermission("feedback:page")
    @Operation(summary = "管理员查询反馈列表", description = "管理员分页查询所有用户反馈，支持类型、状态、星标筛选")
    public Result<PageResult<FeedbackResponse>> getAllFeedbackList(
            @Valid @RequestBody FeedbackPageRequest request) {
        log.debug("管理员查询反馈列表：current={}, size={}, type={}, status={}",
                request.getCurrent(), request.getSize(), request.getType(), request.getStatus());

        PageResult<FeedbackResponse> result = feedbackService.getAllFeedbackList(request);

        return Result.success(result);
    }

    /**
     * 管理员更新反馈状态
     *
     * @param feedbackId 反馈 ID
     * @param status 新状态
     * @return 操作结果
     */
    @PutMapping("/{feedbackId}/status")
    @RequirePermission("feedback:handle")
    @Operation(summary = "更新反馈状态", description = "管理员更新反馈处理状态（0-未读，1-已读，2-已处理）")
    public Result<Void> updateFeedbackStatus(
            @Parameter(description = "反馈 ID", required = true)
            @PathVariable Long feedbackId,
            @Parameter(description = "新状态（0-未读，1-已读，2-已处理）", required = true, example = "1")
            @RequestParam Integer status) {
        log.info("更新反馈状态：feedbackId={}, status={}", feedbackId, status);

        feedbackService.updateFeedbackStatus(feedbackId, status);

        return Result.success();
    }

    /**
     * 管理员更新星标状态
     *
     * @param feedbackId 反馈 ID
     * @param star 星标状态
     * @return 操作结果
     */
    @PutMapping("/{feedbackId}/star")
    @RequirePermission("feedback:handle")
    @Operation(summary = "更新星标状态", description = "管理员标记或取消标记重要反馈（0-否，1-是）")
    public Result<Void> updateFeedbackStar(
            @Parameter(description = "反馈 ID", required = true)
            @PathVariable Long feedbackId,
            @Parameter(description = "星标状态（0-否，1-是）", required = true, example = "1")
            @RequestParam Integer star) {
        log.info("更新星标状态：feedbackId={}, star={}", feedbackId, star);

        feedbackService.updateFeedbackStar(feedbackId, star);

        return Result.success();
    }

    /**
     * 管理员回复反馈
     *
     * @param feedbackId 反馈 ID
     * @param replyContent 回复内容
     * @return 操作结果
     */
    @PostMapping("/{feedbackId}/reply")
    @RequirePermission("feedback:handle")
    @Operation(summary = "回复反馈", description = "管理员回复用户反馈，自动将状态改为已处理")
    public Result<Void> replyFeedback(
            @Parameter(description = "反馈 ID", required = true)
            @PathVariable Long feedbackId,
            @Parameter(description = "回复内容", required = true)
            @RequestParam String replyContent) {
        log.info("回复反馈：feedbackId={}, replyLength={}",
                feedbackId, replyContent != null ? replyContent.length() : 0);

        feedbackService.replyFeedback(feedbackId, replyContent);

        return Result.success();
    }
}
