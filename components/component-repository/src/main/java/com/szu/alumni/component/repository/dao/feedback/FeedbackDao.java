package com.szu.alumni.component.repository.dao.feedback;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/3/12 19:07
 */
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.feedback.request.FeedbackPageRequest;
import com.szu.alumni.component.common.entity.feedback.FeedbackEntity;

import java.util.List;

/**
 * 用户反馈 DAO 接口
 * 提供用户反馈数据的数据库访问方法
 *
 * @author SmartAlumniRecord
 */
public interface FeedbackDao extends IService<FeedbackEntity> {

    /**
     * 分页查询反馈列表
     *
     * @param page 分页对象
     * @param request 查询条件
     * @return 分页结果
     */
    Page<FeedbackEntity> selectFeedbackPage(Page<FeedbackEntity> page, FeedbackPageRequest request);

    /**
     * 根据用户 ID 查询反馈列表
     *
     * @param userId 用户 ID
     * @return 反馈列表
     */
    List<FeedbackEntity> listByUserId(Long userId);

    /**
     * 查询用户的反馈详情
     *
     * @param feedbackId 反馈 ID
     * @param userId 用户 ID
     * @return 反馈实体
     */
    FeedbackEntity getByIdAndUserId(Long feedbackId, Long userId);

    /**
     * 统计用户反馈数量
     *
     * @param userId 用户 ID
     * @return 反馈数量
     */
    Long countByUserId(Long userId);

    /**
     * 统计未读反馈数量
     *
     * @return 未读反馈数量
     */
    Long countUnread();

    /**
     * 统计已处理反馈数量
     *
     * @return 已处理反馈数量
     */
    Long countProcessed();

    /**
     * 更新反馈状态
     *
     * @param feedbackId 反馈 ID
     * @param status 新状态
     * @return 是否成功
     */
    boolean updateStatus(Long feedbackId, Integer status);

    /**
     * 更新星标状态
     *
     * @param feedbackId 反馈 ID
     * @param star 星标状态（0-否，1-是）
     * @return 是否成功
     */
    boolean updateStar(Long feedbackId, Integer star);

    /**
     * 更新回复内容
     *
     * @param feedbackId 反馈 ID
     * @param reply 回复内容
     * @return 是否成功
     */
    boolean updateReply(Long feedbackId, String reply);
}
