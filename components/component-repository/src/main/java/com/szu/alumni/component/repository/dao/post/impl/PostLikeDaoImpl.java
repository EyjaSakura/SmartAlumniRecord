package com.szu.alumni.component.repository.dao.post.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.post.PostLikeEntity;
import com.szu.alumni.component.repository.dao.post.PostLikeDao;
import com.szu.alumni.component.repository.mapper.PostLikeMapper;
import org.springframework.stereotype.Service;

/**
 * 帖子点赞表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class PostLikeDaoImpl extends ServiceImpl<PostLikeMapper, PostLikeEntity> implements PostLikeDao {
    
    @Override
    public boolean existsByPostIdAndUserId(Long postId, Long userId) {
        // 判断用户是否点赞了某个帖子
        return lambdaQuery()
                .eq(PostLikeEntity::getPostId, postId)
                .eq(PostLikeEntity::getUserId, userId)
                .exists();
    }
    
    @Override
    public boolean deleteByPostIdAndUserId(Long postId, Long userId) {
        // 删除点赞记录
        return lambdaUpdate()
                .eq(PostLikeEntity::getPostId, postId)
                .eq(PostLikeEntity::getUserId, userId)
                .remove();
    }
    
    @Override
    public long countByPostId(Long postId) {
        // 查询帖子的点赞数
        return lambdaQuery()
                .eq(PostLikeEntity::getPostId, postId)
                .count();
    }
}

