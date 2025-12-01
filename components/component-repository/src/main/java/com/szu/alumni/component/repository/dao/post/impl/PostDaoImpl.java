package com.szu.alumni.component.repository.dao.post.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.dto.post.request.PostQueryRequest;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.enums.PostStatusEnum;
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
    public Page<PostEntity> pagePosts(Page<PostEntity> page, PostQueryRequest request) {
        // 创建查询条件
        LambdaQueryWrapper<PostEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostEntity::getStatus, PostStatusEnum.NORMAL)
                .eq(request.getClassId() != null, PostEntity::getClassId, request.getClassId())
                .eq(request.getUserId() != null, PostEntity::getUserId, request.getUserId())
                .eq(request.getPostType() != null, PostEntity::getPostType, request.getPostType())
                .gt(request.getHasImage() != null && request.getHasImage(), PostEntity::getImageCount, 0)
                .gt(request.getHasVideo() != null && request.getHasVideo(), PostEntity::getVideoCount, 0);

        // 关键字搜索
        if (StringUtils.isNotBlank(request.getKeyword())) {
            wrapper.and(w -> w.like(PostEntity::getTitle, request.getKeyword())
                    .or()
                    .like(PostEntity::getContent, request.getKeyword()));
        }

        // 排序规则
        switch (request.getSortBy()) {
            // 热度排序：综合权重: 点赞数(2)、评论数(3)、分享数(5)
            case HOT -> wrapper.last("ORDER BY (like_count * 2 + comment_count * 3 + share_count * 5) DESC");
            // TODO: 关注排序（需要关联用户关注表）
            case FOLLOW -> wrapper.orderByDesc(PostEntity::getCreateTime);
            // 时间排序（置顶帖子优先）
            case TIME -> wrapper.orderByDesc(PostEntity::getIsTop).orderByDesc(PostEntity::getCreateTime);
        }

        // 执行查询
        return page(page, wrapper);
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
        return lambdaUpdate().eq(PostEntity::getId, postId)
                .setSql("view_count = view_count + 1")
                .update();
    }
    
    @Override
    public boolean updateLikeCount(Long postId, Integer likeCount) {
        return lambdaUpdate().eq(PostEntity::getId, postId)
                .set(PostEntity::getLikeCount, likeCount)
                .update();
    }
    
    @Override
    public boolean updateViewCount(Long postId, Integer viewCount) {
        return lambdaUpdate().eq(PostEntity::getId, postId)
                .set(PostEntity::getViewCount, viewCount)
                .update();
    }
}

