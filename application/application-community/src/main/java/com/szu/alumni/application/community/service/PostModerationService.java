package com.szu.alumni.application.community.service;

import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.enums.PostEventEnum;

/**
 * 帖子审核服务接口
 * <p>
 * 负责帖子的内容审核，包括：
 * 1. 文本审核
 * 2. 图片审核（TODO）
 * 3. 视频审核（TODO）
 *
 * @author SmartAlumniRecord
 */
public interface PostModerationService {

    /**
     * 异步审核帖子
     * <p>
     * 调用第三方审核接口（腾讯云），审核完成后触发状态机事件
     *
     * @param postEntity 帖子实体
     */
    void moderatePostAsync(PostEntity postEntity);

    /**
     * 同步审核帖子（用于测试或特殊场景）
     *
     * @param postEntity 帖子实体
     * @return 审核结果事件
     */
    PostEventEnum moderatePost(PostEntity postEntity);

    /**
     * 人工审核通过
     *
     * @param postId    帖子ID
     * @param operatorId 操作员ID
     * @param reason    通过原因
     */
    void manualApprove(Long postId, Long operatorId, String reason);

    /**
     * 人工审核屏蔽
     *
     * @param postId    帖子ID
     * @param operatorId 操作员ID
     * @param reason    屏蔽原因
     */
    void manualBlock(Long postId, Long operatorId, String reason);
}

