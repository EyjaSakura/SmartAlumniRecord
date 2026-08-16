package com.szu.alumni.application.community.service.post;

/**
 * 积分帖解锁服务
 */
public interface PostUnlockService {

    /**
     * 解锁积分帖：解锁人扣定价、作者加定价；同一用户对同一帖只扣一次（已解锁则幂等成功）
     *
     * @param postId 帖子ID
     * @return 是否成功
     */
    Boolean unlockPost(Long postId);
}
