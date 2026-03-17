package com.szu.alumni.application.community.service.feedback;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/3/12 19:12
 */
import com.szu.alumni.component.common.dto.feedback.request.FeedbackPageRequest;
import com.szu.alumni.component.common.dto.feedback.request.SubmitFeedbackRequest;
import com.szu.alumni.component.common.dto.feedback.response.FeedbackResponse;
import com.szu.alumni.component.common.dto.page.PageResult;

/**
 * 用户反馈服务接口
 * 提供用户反馈的提交、查询、处理等功能
 *
 * @author SmartAlumniRecord
 */
public interface FeedbackService {

    /**
     * 提交用户反馈
     *
     * @param request 反馈提交请求
     * @return 反馈 ID
     */
    Long submitFeedback(SubmitFeedbackRequest request);

    /**
     * 分页查询我的反馈列表
     *
     * @param request 查询请求
     * @return 反馈列表（分页）
     */
    PageResult<FeedbackResponse> getMyFeedbackList(FeedbackPageRequest request);

    /**
     * 管理员分页查询所有反馈
     *
     * @param request 查询请求
     * @return 反馈列表（分页）
     */
    PageResult<FeedbackResponse> getAllFeedbackList(FeedbackPageRequest request);

    /**
     * 管理员更新反馈状态
     *
     * @param feedbackId 反馈 ID
     * @param status 新状态
     */
    void updateFeedbackStatus(Long feedbackId, Integer status);

    /**
     * 管理员更新星标状态
     *
     * @param feedbackId 反馈 ID
     * @param star 星标状态（0-否，1-是）
     */
    void updateFeedbackStar(Long feedbackId, Integer star);

    /**
     * 管理员回复反馈
     *
     * @param feedbackId 反馈 ID
     * @param replyContent 回复内容
     */
    void replyFeedback(Long feedbackId, String replyContent);
}