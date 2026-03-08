package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.post.PostCommentEntity;
import jakarta.validation.constraints.NotNull;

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
    
    /**
     * 批量查询多个父评论的子评论（每个父评论最多返回指定数量）
     * 
     * @param parentIds 父评论ID列表
     * @return 子评论列表
     */
    List<PostCommentEntity> listByParentIds(List<Long> parentIds);
    
    /**
     * 批量统计多个父评论的子评论数量
     * 
     * @param parentIds 父评论ID列表
     * @return Map<父评论ID, 子评论数量>
     */
    java.util.Map<Long, Long> countByParentIds(List<Long> parentIds);
    
    /**
     * 分页查询某个一级评论的子评论
     * 
     * @param rootId 一级评论ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    Page<PostCommentEntity> pageByRootId(Long postId,Long rootId, Integer pageNum, Integer pageSize);

    /**
     * 获取某个父评论的路径
     * 只查询了路径
     * @param parentId 父评论ID
     */
    PostCommentEntity getParentCommentPath(Long parentId);

    /**
     *  评论回复数+1
     * @param rootId  一级评论ID
     */
    Boolean increaseReplyCount(Long rootId);

    /**
     *  获取某个帖子的置顶评论
     * @param postId  帖子ID
     * @return  置顶评论
     */
    PostCommentEntity existsTopComment(Long postId);

    /**
     *  更新评论回复数
     * @param commentId  评论ID
     * @param increment  回复数变化量
     */
    Boolean updateReplyCount(Long commentId, Integer increment);

    /**
     *  更新评论热度
     * @param commentId   评论ID
     * @param hotScore    热度分
     * @return
     */
    Boolean updateHotScore(Long commentId, Double hotScore);
}

