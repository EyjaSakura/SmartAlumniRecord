package com.szu.alumni.component.repository.dao.post.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.mapper.PostMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 帖子表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class PostDaoImpl extends ServiceImpl<PostMapper, PostEntity> implements PostDao {
    
    @Override
    public List<PostEntity> listByUserId(Long userId) {
        // 根据用户ID查询帖子列表，按创建时间倒序
        return lambdaQuery()
                .eq(PostEntity::getUserId, userId)
                .eq(PostEntity::getStatus, 1)
                .orderByDesc(PostEntity::getCreateTime)
                .list();
    }
    
    @Override
    public List<PostEntity> listByClassId(Long classId) {
        // 根据班级ID查询帖子列表，置顶帖子在前
        return lambdaQuery()
                .eq(PostEntity::getClassId, classId)
                .eq(PostEntity::getStatus, 1)
                .orderByDesc(PostEntity::getIsTop)
                .orderByDesc(PostEntity::getCreateTime)
                .list();
    }
    
    @Override
    public boolean increaseLikeCount(Long postId) {
        // 帖子点赞数+1
        return lambdaUpdate()
                .eq(PostEntity::getId, postId)
                .setSql("like_count = like_count + 1")
                .update();
    }
    
    @Override
    public boolean decreaseLikeCount(Long postId) {
        // 帖子点赞数-1（确保不小于0）
        return lambdaUpdate()
                .eq(PostEntity::getId, postId)
                .setSql("like_count = CASE WHEN like_count > 0 THEN like_count - 1 ELSE 0 END")
                .update();
    }
    
    @Override
    public boolean increaseCommentCount(Long postId) {
        // 帖子评论数+1
        return lambdaUpdate()
                .eq(PostEntity::getId, postId)
                .setSql("comment_count = comment_count + 1")
                .update();
    }
}

