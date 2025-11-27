package com.szu.alumni.component.repository.dao.post.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.post.PostCommentEntity;
import com.szu.alumni.component.repository.dao.post.PostCommentDao;
import com.szu.alumni.component.repository.mapper.PostCommentMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 帖子评论表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class PostCommentDaoImpl extends ServiceImpl<PostCommentMapper, PostCommentEntity> implements PostCommentDao {
    
    @Override
    public List<PostCommentEntity> listByPostId(Long postId) {
        // 根据帖子ID查询顶级评论列表，按创建时间倒序
        return lambdaQuery()
                .eq(PostCommentEntity::getPostId, postId)
                .eq(PostCommentEntity::getParentId, 0)
                .eq(PostCommentEntity::getStatus, 1)
                .orderByDesc(PostCommentEntity::getCreateTime)
                .list();
    }
    
    @Override
    public List<PostCommentEntity> listByParentId(Long parentId) {
        // 根据父评论ID查询子评论列表，按创建时间正序
        return lambdaQuery()
                .eq(PostCommentEntity::getParentId, parentId)
                .eq(PostCommentEntity::getStatus, 1)
                .orderByAsc(PostCommentEntity::getCreateTime)
                .list();
    }
    
    @Override
    public boolean increaseLikeCount(Long commentId) {
        // 调用Mapper的自定义方法增加点赞数
        return baseMapper.increaseLikeCount(commentId) > 0;
    }
    
    @Override
    public boolean decreaseLikeCount(Long commentId) {
        // 调用Mapper的自定义方法减少点赞数（确保不小于0）
        return baseMapper.decreaseLikeCount(commentId) > 0;
    }
}

