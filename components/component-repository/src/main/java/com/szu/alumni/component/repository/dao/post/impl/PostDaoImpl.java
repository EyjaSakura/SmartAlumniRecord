package com.szu.alumni.component.repository.dao.post.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
    public Page<PostEntity> pagePosts(Page<PostEntity> page, LambdaQueryWrapper<PostEntity> queryWrapper) {
        // 使用 MyBatis-Plus 的 page 方法进行分页查询
        return page(page, queryWrapper);
    }
    
    @Override
    public boolean increaseLikeCount(Long postId) {
        // 调用Mapper的自定义方法增加点赞数
        return baseMapper.increaseLikeCount(postId) > 0;
    }
    
    @Override
    public boolean decreaseLikeCount(Long postId) {
        // 调用Mapper的自定义方法减少点赞数（确保不小于0）
        return baseMapper.decreaseLikeCount(postId) > 0;
    }
    
    @Override
    public boolean increaseCommentCount(Long postId) {
        // 调用Mapper的自定义方法增加评论数
        return baseMapper.increaseCommentCount(postId) > 0;
    }
    
    @Override
    public boolean decreaseCommentCount(Long postId) {
        // 调用Mapper的自定义方法减少评论数（确保不小于0）
        return baseMapper.decreaseCommentCount(postId) > 0;
    }
    
    @Override
    public boolean increaseShareCount(Long postId) {
        // 调用Mapper的自定义方法增加分享数
        return baseMapper.increaseShareCount(postId) > 0;
    }
    
    @Override
    public boolean increaseViewCount(Long postId) {
        // 调用Mapper的自定义方法增加浏览次数
        return baseMapper.increaseViewCount(postId) > 0;
    }
}

