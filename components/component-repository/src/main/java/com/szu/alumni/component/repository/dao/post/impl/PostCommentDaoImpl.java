package com.szu.alumni.component.repository.dao.post.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.post.PostCommentEntity;
import com.szu.alumni.component.repository.dao.post.PostCommentDao;
import com.szu.alumni.component.repository.mapper.PostCommentMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 帖子评论表的数据库访问实现类
 * 使用MyBatis-Plus在DAO层实现业务逻辑，不在Mapper中编写SQL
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
                .eq(PostCommentEntity::getParentId, 0L)
                .eq(PostCommentEntity::getStatus, 1)
                .orderByDesc(PostCommentEntity::getCreateTime)
                .list();
    }
    
    @Override
    public Page<PostCommentEntity> pageByPostId(Long postId, Integer pageNum, Integer pageSize) {
        // 分页查询帖子的顶级评论，按热度分倒序
        Page<PostCommentEntity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PostCommentEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PostCommentEntity::getPostId, postId)
                .eq(PostCommentEntity::getParentId, 0L)
                .eq(PostCommentEntity::getStatus, 1)
                .orderByDesc(PostCommentEntity::getHotScore);
        return page(page, queryWrapper);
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
    public Long countByParentId(Long parentId) {
        // 统计子评论数量
        return lambdaQuery()
                .eq(PostCommentEntity::getParentId, parentId)
                .eq(PostCommentEntity::getStatus, 1)
                .count();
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
    
    @Override
    public int deleteByParentId(Long parentId) {
        // 删除某条评论下的所有子评论（软删除，修改状态）
        return lambdaUpdate()
                .eq(PostCommentEntity::getParentId, parentId)
                .set(PostCommentEntity::getStatus, 0)
                .update() ? 1 : 0;
    }
    
    @Override
    public List<PostCommentEntity> listByParentIds(List<Long> parentIds) {
        // 批量查询多个父评论的子评论，按父评论ID和创建时间正序
        if (parentIds == null || parentIds.isEmpty()) {
            return List.of();
        }
        return lambdaQuery()
                .in(PostCommentEntity::getParentId, parentIds)
                .eq(PostCommentEntity::getStatus, 1)
                .orderByAsc(PostCommentEntity::getParentId)
                .orderByAsc(PostCommentEntity::getCreateTime)
                .list();
    }
    
    @Override
    public java.util.Map<Long, Long> countByParentIds(List<Long> parentIds) {
        // 批量统计多个父评论的子评论数量
        if (parentIds == null || parentIds.isEmpty()) {
            return java.util.Collections.emptyMap();
        }
        
        // 查询所有子评论
        List<PostCommentEntity> replies = lambdaQuery()
                .in(PostCommentEntity::getParentId, parentIds)
                .eq(PostCommentEntity::getStatus, 1)
                .select(PostCommentEntity::getParentId)
                .list();
        
        // 按父评论ID分组统计
        return replies.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        PostCommentEntity::getParentId,
                        java.util.stream.Collectors.counting()
                ));
    }
    
    @Override
    public Page<PostCommentEntity> pageByRootId(Long postId,Long rootId, Integer pageNum, Integer pageSize) {
        // 分页查询某个一级评论的子评论
        // 按构造的树路径正序
        Page<PostCommentEntity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PostCommentEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(PostCommentEntity::getPostId, postId)
                .eq(PostCommentEntity::getRootId, rootId)
                .eq(PostCommentEntity::getStatus, 1)
                .orderByAsc(PostCommentEntity::getPath);
        return page(page, queryWrapper);
    }

    /**
     * 获取某个父评论的路径
     *
     * @param parentId 父评论ID
     */
    @Override
    public PostCommentEntity getParentCommentPath(Long parentId) {
        return lambdaQuery()
                .select(PostCommentEntity::getId, PostCommentEntity::getPath)
                .eq(PostCommentEntity::getId, parentId)
                .one();
    }

    /**
     * 评论回复数+1
     *
     * @param rootId 一级评论ID
     */
    @Override
    public Boolean increaseReplyCount(Long rootId) {
        return lambdaUpdate()
                .eq(PostCommentEntity::getId, rootId)
                .setSql("reply_count = reply_count + 1")
                .update();
    }

    /**
     * 获取某个帖子的置顶评论
     *
     * @param postId 帖子ID
     * @return 置顶评论
     */
    @Override
    public PostCommentEntity existsTopComment(Long postId) {
        return lambdaQuery()
                .eq(PostCommentEntity::getPostId, postId)
                .eq(PostCommentEntity::getHotScore,Double.MAX_VALUE)
                .one();
    }

    /**
     * 更新评论回复数
     *
     * @param commentId 评论ID
     * @param increment 回复数变化量
     */
    @Override
    public Boolean updateReplyCount(Long commentId, Integer increment) {
        return lambdaUpdate()
                .eq(PostCommentEntity::getId, commentId)
                .setSql("reply_count = reply_count + " + increment)
                .update();
    }

    /**
     * 更新评论热度
     *
     * @param commentId 评论ID
     * @param hotScore  热度分
     * @return
     */
    @Override
    public Boolean updateHotScore(Long commentId, Double hotScore) {
        return lambdaUpdate()
                .eq(PostCommentEntity::getId, commentId)
                .setSql("hot_score = " + hotScore)
                .update();
    }
}

