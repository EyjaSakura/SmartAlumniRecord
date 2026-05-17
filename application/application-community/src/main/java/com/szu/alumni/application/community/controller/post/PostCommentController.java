package com.szu.alumni.application.community.controller.post;

import com.szu.alumni.application.community.service.post.PostCommentService;
import com.szu.alumni.component.aop.annotation.ScoreOperation;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.post.request.*;
import com.szu.alumni.component.common.dto.post.response.ReplyCommentResponse;
import com.szu.alumni.component.common.dto.post.response.TopCommentResponse;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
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
     * 分页获取帖子一级评论
     * @param request 分页请求
     */
    @PostMapping("/comments")
    @Operation(summary = "分页获取帖子一级评论", description = "分页查询帖子的一级评论")
    public Result<PageResult<TopCommentResponse>> getTopCommentPage(@RequestBody TopCommentPageRequest request) {
        return Result.success(postCommentService.getTopCommentPage(request));
    }

    /**
     * 分页展开获取一级评论的回复评论
     * @param request 分页请求
     */
    @PostMapping("/comments/replies")
    @Operation(summary = "分页展开获取一级评论的回复评论", description = "分页展开获取一级评论的回复评论")
    public Result<PageResult<ReplyCommentResponse>> getReplyCommentPage(@RequestBody ReplyCommentPageRequest  request) {
        return Result.success(postCommentService.getReplyCommentPage(request));
    }

    /**
     * 发表一级评论
     * @param request 发表一级评论的请求
     * @return 新增的评论ID
     */
    @PostMapping("/publish/comments")
    @RequirePermission("post:comment:publish")
    @ScoreOperation("post_comment_publish")
    @Operation(summary = "发表一级评论", description = "发表新评论")
    public Result<Long> publishTopComment(@RequestBody TopCommentPublishRequest request) {
        return Result.success(postCommentService.publishTopComment(request));

    }

    /**
     * 回复评论
     * @return 操作结果
     */
    @PostMapping("/publish/comments/replies")
    @RequirePermission("post:comment:publish")
    @ScoreOperation("post_comment_publish")
    @Operation(summary = "回复评论", description = "回复某条评论")
    public Result<Long> publishReplyComment(@RequestBody ReplyCommentPublishRequest request) {
        return Result.success(postCommentService.publishReplyComment(request));
    }

    /**
     * 点赞评论
     * @return 操作结果
     */
    @PostMapping("/comments/{commentId}/like")
    @RequirePermission("post:comment:like")
    @Operation(summary = "点赞评论", description = "对评论进行点赞")
    public Result<Boolean> likeComment(@PathVariable Long commentId) {
        return Result.success(postCommentService.likeComment(commentId));
    }

    /**
     * 取消点赞
     * @return 操作结果
     */
    @DeleteMapping("/comments/{commentId}/unlike")
    @RequirePermission("post:comment:unlike")
    @Operation(summary = "取消点赞", description = "取消对评论的点赞")
    public Result<Boolean> unlikeComment(@PathVariable Long commentId) {
        return Result.success(postCommentService.unlikeComment(commentId));
    }

    /**
     * 置顶评论
     */
    @PostMapping("/comments/top")
    @Operation(summary = "置顶评论", description = "将评论置顶，若已有置顶，则会取消之前置顶 并替换")
    public Result<Boolean> topComment(@Valid @RequestBody TopCommentActionRequest  request) {
        return Result.success(postCommentService.topComment(request));
    }

    /**
     * 取消置顶评论
     */
    @DeleteMapping("/comments/cancelTop")
    @Operation(summary = "取消置顶评论", description = "将评论取消置顶")
    public Result<Boolean> cancelTopComment(@Valid @RequestBody TopCommentActionRequest  request) {
        return Result.success(postCommentService.cancelTopComment(request));
    }

}

