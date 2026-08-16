package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.post.PostTipEntity;

/**
 * 帖子打赏 DAO
 */
public interface PostTipDao extends IService<PostTipEntity> {

    /**
     * 判断用户是否已打赏过该帖
     */
    boolean existsByPostIdAndUserId(Long postId, Long userId);
}
