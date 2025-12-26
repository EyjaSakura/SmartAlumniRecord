package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.post.PostCommentEntity;

import java.util.List;

/**
 * 帖子评论表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface PostCommentDao extends IService<PostCommentEntity> {
    
    /**
     * 根据帖子ID查询评论列表（只查顶级评论，状态为正常）
     * 按创建时间倒序排列
     * 
     * @param postId 帖子ID
     * @return 评论列表
     */
    List<PostCommentEntity> listByPostId(Long postId);
    
    /**
     * 分页查询帖子的顶级评论
     * 
     * @param postId 帖子ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    Page<PostCommentEntity> pageByPostId(Long postId, Integer pageNum, Integer pageSize);
    
    /**
     * 根据父评论ID查询子评论列表（状态为正常）
     * 按创建时间正序排列
     * 
     * @param parentId 父评论ID
     * @return 评论列表
     */
    List<PostCommentEntity> listByParentId(Long parentId);
    
    /**
     * 统计子评论数量
     * 
     * @param parentId 父评论ID
     * @return 子评论数量
     */
    Long countByParentId(Long parentId);
    
    /**
     * 评论点赞数+1
     * 
     * @param commentId 评论ID
     * @return 是否成功
     */
    boolean increaseLikeCount(Long commentId);
    
    /**
     * 评论点赞数-1（确保不小于0）
     * 
     * @param commentId 评论ID
     * @return 是否成功
     */
    boolean decreaseLikeCount(Long commentId);
    
    /**
     * 删除某条评论下的所有子评论（软删除）
     * 
     * @param parentId 父评论ID
     * @return 影响行数
     */
    int deleteByParentId(Long parentId);
}

