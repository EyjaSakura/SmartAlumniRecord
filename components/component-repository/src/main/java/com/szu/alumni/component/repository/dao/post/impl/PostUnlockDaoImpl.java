package com.szu.alumni.component.repository.dao.post.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.post.PostUnlockEntity;
import com.szu.alumni.component.repository.dao.post.PostUnlockDao;
import com.szu.alumni.component.repository.mapper.PostUnlockMapper;
import org.springframework.stereotype.Service;

/**
 * 帖子解锁 DAO 实现
 */
@Service
public class PostUnlockDaoImpl extends ServiceImpl<PostUnlockMapper, PostUnlockEntity> implements PostUnlockDao {

    @Override
    public boolean existsByPostIdAndUserId(Long postId, Long userId) {
        return lambdaQuery()
                .eq(PostUnlockEntity::getPostId, postId)
                .eq(PostUnlockEntity::getUserId, userId)
                .exists();
    }
}
