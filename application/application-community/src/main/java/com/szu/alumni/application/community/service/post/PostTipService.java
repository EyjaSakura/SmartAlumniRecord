package com.szu.alumni.application.community.service.post;

import com.szu.alumni.component.common.dto.post.request.PostTipRequest;

/**
 * 帖子打赏服务
 */
public interface PostTipService {

    /**
     * 打赏帖子：打赏人扣分、作者加分；同一用户对同一帖只能打赏一次
     *
     * @param postId  帖子ID
     * @param request 打赏请求（含金额）
     * @return 是否成功
     */
    Boolean tipPost(Long postId, PostTipRequest request);
}
