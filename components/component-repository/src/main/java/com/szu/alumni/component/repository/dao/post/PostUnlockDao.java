package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.post.PostUnlockEntity;

/**
 * 帖子解锁 DAO
 */
public interface PostUnlockDao extends IService<PostUnlockEntity> {

    /**
     * 判断用户是否已解锁该帖
     */
    boolean existsByPostIdAndUserId(Long postId, Long userId);
}
