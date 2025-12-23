package com.szu.alumni.component.repository.dao.post.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.post.PostReviewEntity;
import com.szu.alumni.component.repository.dao.post.PostReviewDao;
import com.szu.alumni.component.repository.mapper.PostReviewMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 帖子审核表的数据库访问实现类
 * 
 * @author SZU Alumni Team
 */
@Service
public class PostReviewDaoImpl extends ServiceImpl<PostReviewMapper, PostReviewEntity> implements PostReviewDao {
    
    @Override
    public List<PostReviewEntity> listByPostId(Long postId) {
        // 根据帖子ID查询审核记录，按创建时间升序（显示审核时间线）
        return lambdaQuery()
                .eq(PostReviewEntity::getPostId, postId)
                .orderByAsc(PostReviewEntity::getCreateTime)
                .list();
    }
    
    @Override
    public PostReviewEntity getLatestByPostId(Long postId) {
        // 查询指定帖子的最新审核记录
        return lambdaQuery()
                .eq(PostReviewEntity::getPostId, postId)
                .orderByDesc(PostReviewEntity::getCreateTime)
                .last("LIMIT 1")
                .one();
    }
}

