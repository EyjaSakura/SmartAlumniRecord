package com.szu.alumni.application.community.service.post;

import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.post.request.ReplyCommentPageRequest;
import com.szu.alumni.component.common.dto.post.request.ReplyCommentPublishRequest;
import com.szu.alumni.component.common.dto.post.request.TopCommentPublishRequest;
import com.szu.alumni.component.common.dto.post.request.TopCommentPageRequest;
import com.szu.alumni.component.common.dto.post.response.ReplyCommentResponse;
import com.szu.alumni.component.common.dto.post.response.TopCommentResponse;

/**
 * 帖子评论服务接口
 * 提供评论的增删改查、点赞等功能
 * 
 * @author SmartAlumniRecord
 */
public interface PostCommentService {

    /**
     * 分页获取帖子一级评论
     * @param request 分页请求
     * @return 评论列表（分页）
     */
    PageResult<TopCommentResponse> getTopCommentPage(TopCommentPageRequest request);

    /**
     * 分页展开获取一级评论的回复评论
     * @param request 分页请求
     */
    PageResult<ReplyCommentResponse> getReplyCommentPage(ReplyCommentPageRequest request);

    /**
     * 发表一级评论
     * @param request 评论请求
     * @return 评论ID
     */
    Long publishTopComment(TopCommentPublishRequest request);

    /**
     * 回复评论
     * @param request 回复评论请求
     * @return 新增的评论ID
     */
    Long publishReplyComment(ReplyCommentPublishRequest request);

    /**
     * 点赞评论
     *
     * @param commentId 评论ID
     */
    Boolean likeComment(Long commentId);

    /**
     * 取消点赞
     *
     * @param commentId 评论ID
     */
    Boolean unlikeComment(Long commentId);
}

