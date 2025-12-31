package com.szu.alumni.application.community.service.post;

import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.post.request.CommentPublishRequest;
import com.szu.alumni.component.common.dto.post.response.CommentReplyResponse;
import com.szu.alumni.component.common.dto.post.response.CommentResponse;

/**
 * 帖子评论服务接口
 * 提供评论的增删改查、点赞等功能
 * 
 * @author SmartAlumniRecord
 */
public interface PostCommentService {

    /**
     * 分页查询帖子的评论列表
     * 
     * @param postId 帖子ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 评论列表（分页）
     */
    PageResult<CommentResponse> getCommentList(Long postId, Integer pageNum, Integer pageSize);

    /**
     * 发表评论或回复
     * 
     * @param postId 帖子ID
     * @param request 评论请求
     * @return 评论ID
     */
    Long publishComment(Long postId, CommentPublishRequest request);

    /**
     * 撤销评论（2分钟内）
     * 
     * @param commentId 评论ID
     */
    void deleteComment(Long commentId);

    /**
     * 点赞评论
     * 
     * @param commentId 评论ID
     */
    void likeComment(Long commentId);

    /**
     * 取消点赞
     * 
     * @param commentId 评论ID
     */
    void unlikeComment(Long commentId);
    
    /**
     * 分页查询某条评论的子评论列表
     * 
     * @param commentId 评论ID（父评论）
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 子评论列表（分页）
     */
    PageResult<CommentReplyResponse> getReplyList(Long commentId, Integer pageNum, Integer pageSize);
}

