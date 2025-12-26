package com.szu.alumni.component.repository.dao.post.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.post.PostCommentLikeEntity;
import com.szu.alumni.component.repository.dao.post.PostCommentLikeDao;
import com.szu.alumni.component.repository.mapper.PostCommentLikeMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 评论点赞表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class PostCommentLikeDaoImpl extends ServiceImpl<PostCommentLikeMapper, PostCommentLikeEntity> implements PostCommentLikeDao {

    @Override
    public boolean existsByCommentIdAndUserId(Long commentId, Long userId) {
        // 判断用户是否点赞了某条评论
        return lambdaQuery()
                .eq(PostCommentLikeEntity::getCommentId, commentId)
                .eq(PostCommentLikeEntity::getUserId, userId)
                .exists();
    }
    
    @Override
    public boolean deleteByCommentIdAndUserId(Long commentId, Long userId) {
        // 删除点赞记录（取消点赞）
        return lambdaUpdate()
                .eq(PostCommentLikeEntity::getCommentId, commentId)
                .eq(PostCommentLikeEntity::getUserId, userId)
                .remove();
    }
    
    @Override
    public long countByCommentId(Long commentId) {
        // 查询评论的点赞数
        return lambdaQuery()
                .eq(PostCommentLikeEntity::getCommentId, commentId)
                .count();
    }
    
    @Override
    public List<Long> listCommentIdsByUserId(Long userId) {
        // 查询用户点赞的评论ID列表
        return lambdaQuery()
                .eq(PostCommentLikeEntity::getUserId, userId)
                .orderByDesc(PostCommentLikeEntity::getCreateTime)
                .list()
                .stream()
                .map(PostCommentLikeEntity::getCommentId)
                .toList();
    }

    @Override
    public List<Long> listUserIdsByCommentId(Long commentId) {
        // 查询评论点赞的用户ID列表
        return lambdaQuery()
                .eq(PostCommentLikeEntity::getCommentId, commentId)
                .orderByDesc(PostCommentLikeEntity::getCreateTime)
                .list()
                .stream()
                .map(PostCommentLikeEntity::getUserId)
                .toList();
    }
}

