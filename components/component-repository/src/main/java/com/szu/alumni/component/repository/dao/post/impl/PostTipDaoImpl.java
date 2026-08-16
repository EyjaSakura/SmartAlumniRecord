package com.szu.alumni.component.repository.dao.post.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.post.PostTipEntity;
import com.szu.alumni.component.repository.dao.post.PostTipDao;
import com.szu.alumni.component.repository.mapper.PostTipMapper;
import org.springframework.stereotype.Service;

/**
 * 帖子打赏 DAO 实现
 */
@Service
public class PostTipDaoImpl extends ServiceImpl<PostTipMapper, PostTipEntity> implements PostTipDao {

    @Override
    public boolean existsByPostIdAndUserId(Long postId, Long userId) {
        return lambdaQuery()
                .eq(PostTipEntity::getPostId, postId)
                .eq(PostTipEntity::getUserId, userId)
                .exists();
    }
}
