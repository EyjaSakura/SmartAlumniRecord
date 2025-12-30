package com.szu.alumni.application.community.controller.post;

import com.szu.alumni.application.community.service.post.PostCommentService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.post.request.CommentPublishRequest;
import com.szu.alumni.component.common.dto.post.response.CommentReplyResponse;
import com.szu.alumni.component.common.dto.post.response.CommentResponse;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 帖子评论控制器
 * 提供评论的增删改查、点赞等接口
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/community/posts")
@RequiredArgsConstructor
@Tag(name = "帖子评论管理", description = "帖子评论相关接口")
@RequirePermission("post")
public class PostCommentController {

    private final PostCommentService postCommentService;

    /**
     * 分页查询帖子的评论列表
     * 
     * @param postId 帖子ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 评论列表（分页）
     */
    @GetMapping("/{postId}/comments")
    @Operation(summary = "分页查询评论列表", description = "分页查询帖子的评论列表，包含顶级评论和部分回复")
    public Result<PageResult<CommentResponse>> getCommentList(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId,
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer pageSize) {
        // 记录日志
        log.debug("查询评论列表：postId={}, pageNum={}, pageSize={}", postId, pageNum, pageSize);
        
        // 调用服务查询评论列表
        PageResult<CommentResponse> result = postCommentService.getCommentList(postId, pageNum, pageSize);
        
        // 返回成功响应
        return Result.success(result);
    }

    /**
     * 发表评论或回复
     * 
     * @param postId 帖子ID
     * @param request 评论请求
     * @return 评论ID
     */
    @PostMapping("/{postId}/comments")
    @RequirePermission("post:comment")
    @Operation(summary = "发表评论", description = "发表新评论或回复已有评论")
    public Result<Long> publishComment(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId,
            @Valid @RequestBody CommentPublishRequest request) {
        // 记录日志
        log.info("发表评论：postId={}, parentId={}", postId, request.getParentId());
        
        // 调用服务发表评论
        Long commentId = postCommentService.publishComment(postId, request);
        
        // 返回成功响应
        return Result.success("评论成功", commentId);
    }

    /**
     * 撤销评论（2分钟内）
     * 
     * @param commentId 评论ID
     * @return 操作结果
     */
    @DeleteMapping("/comments/{commentId}")
    @RequirePermission("post:comment:delete")
    @Operation(summary = "撤销评论", description = "撤销自己的评论（仅限2分钟内）")
    public Result<String> deleteComment(
            @Parameter(description = "评论ID", required = true)
            @PathVariable Long commentId) {
        // 记录日志
        log.info("撤销评论：commentId={}", commentId);
        
        // 调用服务撤销评论
        postCommentService.deleteComment(commentId);
        
        // 返回成功响应
        return Result.success("撤销成功");
    }

    /**
     * 点赞评论
     * 
     * @param commentId 评论ID
     * @return 操作结果
     */
    @PostMapping("/comments/{commentId}/like")
    @RequirePermission("post:comment:like")
    @Operation(summary = "点赞评论", description = "对评论进行点赞")
    public Result<String> likeComment(
            @Parameter(description = "评论ID", required = true)
            @PathVariable Long commentId) {
        // 记录日志
        log.debug("点赞评论：commentId={}", commentId);
        
        // 调用服务点赞评论
        postCommentService.likeComment(commentId);
        
        // 返回成功响应
        return Result.success("点赞成功");
    }

    /**
     * 取消点赞
     * 
     * @param commentId 评论ID
     * @return 操作结果
     */
    @DeleteMapping("/comments/{commentId}/like")
    @RequirePermission("post:comment:unlike")
    @Operation(summary = "取消点赞", description = "取消对评论的点赞")
    public Result<String> unlikeComment(
            @Parameter(description = "评论ID", required = true)
            @PathVariable Long commentId) {
        // 记录日志
        log.debug("取消点赞评论：commentId={}", commentId);
        
        // 调用服务取消点赞
        postCommentService.unlikeComment(commentId);
        
        // 返回成功响应
        return Result.success("取消点赞成功");
    }

    /**
     * 分页查询某条评论的子评论列表
     * 
     * @param commentId 评论ID（父评论）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 子评论列表（分页）
     */
    @GetMapping("/comments/{commentId}/replies")
    @Operation(summary = "分页查询子评论", description = "查询某条顶级评论的子评论列表")
    public Result<PageResult<CommentReplyResponse>> getReplyList(
            @Parameter(description = "评论ID（父评论）", required = true)
            @PathVariable Long commentId,
            @Parameter(description = "页码", example = "1")
            @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小", example = "10")
            @RequestParam(defaultValue = "10") Integer pageSize) {
        // 记录日志
        log.debug("查询子评论列表：commentId={}, pageNum={}, pageSize={}", commentId, pageNum, pageSize);
        
        // 调用服务查询子评论列表
        PageResult<CommentReplyResponse> result = postCommentService.getReplyList(commentId, pageNum, pageSize);
        
        // 返回成功响应
        return Result.success(result);
    }
}

