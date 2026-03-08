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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    public Page<PostEntity> pagePosts(Page<PostEntity> page, PostQueryRequest request, List<PostStatusEnum> postStatusEnumList) {
        // 如果需要连表查询（有学院ID筛选或公司筛选），使用自定义SQL
        boolean needJoinUser = (request.getCollegeIds() != null && !request.getCollegeIds().isEmpty());
        
        if (needJoinUser || StringUtils.isNotBlank(request.getCompany())) {
            // 调用自定义的连表查询方法
            return baseMapper.pagePostsWithUser(page, request, postStatusEnumList);
        }
        
        // 否则使用 MyBatis-Plus 的 LambdaQueryWrapper（性能更好）
        // 创建查询条件
        LambdaQueryWrapper<PostEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(PostEntity::getStatus, postStatusEnumList)
                .eq(request.getClassId() != null, PostEntity::getClassId, request.getClassId())
                .eq(request.getUserId() != null, PostEntity::getUserId, request.getUserId())
                .eq(request.getPostType() != null, PostEntity::getPostType, request.getPostType());

        // 标签筛选（in 查询，包含任一标签即可）
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            wrapper.and(w -> {
                boolean first = true;
                for (String tag : request.getTags()) {
                    // 第一个条件直接 apply，后续条件使用 or
                    if (first) {
                        w.apply("JSON_CONTAINS(tags, {0})", "\"" + tag + "\"");
                        first = false;
                    } else {
                        w.or().apply("JSON_CONTAINS(tags, {0})", "\"" + tag + "\"");
                    }
                }
            });
        }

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

    @Override
    public void increaseCommentCount(Long postId) {
        lambdaUpdate().eq(PostEntity::getId, postId)
                .setSql("comment_count = comment_count + 1")
                .update();
    }

    @Override
    public void decreaseCommentCount(Long postId) {
        lambdaUpdate().eq(PostEntity::getId, postId)
                .setSql("comment_count = comment_count - 1")
                .update();
    }

    @Override
    public void increaseLikeCountDirectly(Long postId) {
        lambdaUpdate().eq(PostEntity::getId, postId)
                .setSql("like_count = like_count + 1")
                .update();
    }

    @Override
    public void decreaseLikeCountDirectly(Long postId) {
        lambdaUpdate().eq(PostEntity::getId, postId)
                .setSql("like_count = like_count - 1")
                .update();

    }

    @Override
    public void increaseViewCountDirectly(Long postId) {
        lambdaUpdate().eq(PostEntity::getId, postId)
                .setSql("view_count = view_count + 1")
                .update();

    }

    @Override
    public Integer getLikeCountDirectly(Long postId) {
        return lambdaQuery().eq(PostEntity::getId, postId)
                .select(PostEntity::getLikeCount)
                .one()
                .getLikeCount();
    }

    @Override
    public Long getViewCountDirectly(Long postId) {
        return lambdaQuery().eq(PostEntity::getId, postId)
                .select(PostEntity::getViewCount)
                .one()
                .getViewCount();

    }

    @Override
    public Page<PostEntity> pageUserPublishedPosts(Page<PostEntity> page, Long userId) {
        // 分页查询用户发布的正常状态帖子，按创建时间倒序
        return lambdaQuery()
                .eq(PostEntity::getUserId, userId)
                .eq(PostEntity::getStatus, PostStatusEnum.NORMAL)
                .orderByDesc(PostEntity::getCreateTime)
                .page(page);
    }

    @Override
    public Page<PostEntity> pageNormalPostsForHeatCheck(Page<PostEntity> page) {
        // 分页查询正常状态的帖子，只查询冷热判断需要的字段（id、点赞数、评论数、浏览量）
        return lambdaQuery()
                .eq(PostEntity::getStatus, PostStatusEnum.NORMAL)
                .select(PostEntity::getId, PostEntity::getLikeCount, PostEntity::getCommentCount, PostEntity::getViewCount)
                .page(page);
    }

    // ==================== 推荐系统专用方法实现 ====================

    @Override
    public List<PostEntity> listByIdsAndStatus(List<Long> postIds, PostStatusEnum status) {
        // 根据ID列表和状态批量查询帖子
        if (postIds == null || postIds.isEmpty()) {
            return List.of();
        }
        return lambdaQuery()
                .in(PostEntity::getId, postIds)
                .eq(PostEntity::getStatus, status)
                .list();
    }

    @Override
    public List<PostEntity> listRecentByUserIds(List<Long> userIds, java.time.LocalDateTime startTime, int limit) {
        // 查询指定用户列表最近发布的帖子，用于好友动态召回
        if (userIds == null || userIds.isEmpty()) {
            return List.of();
        }
        return lambdaQuery()
                .in(PostEntity::getUserId, userIds)
                .eq(PostEntity::getStatus, PostStatusEnum.NORMAL.getValue())
                .ge(PostEntity::getCreateTime, startTime)
                .orderByDesc(PostEntity::getCreateTime)
                .last("LIMIT " + limit)
                .list();
    }

    @Override
    public List<PostEntity> listByTagAndStatus(String tag, java.time.LocalDateTime startTime, int limit) {
        // 查询包含指定标签的最近帖子，用于标签召回
        // 使用JSON_CONTAINS查询tags字段
        return lambdaQuery()
                .eq(PostEntity::getStatus, PostStatusEnum.NORMAL.getValue())
                .ge(PostEntity::getCreateTime, startTime)
                .apply("JSON_CONTAINS(tags, JSON_QUOTE({0}))", tag)
                .orderByDesc(PostEntity::getCreateTime)
                .last("LIMIT " + limit)
                .list();
    }

    @Override
    public List<PostEntity> listRecentByStatus(java.time.LocalDateTime startTime) {
        // 查询最近的正常状态帖子，用于推荐系统定时任务和向量生成
        return lambdaQuery()
                .eq(PostEntity::getStatus, PostStatusEnum.NORMAL.getValue())
                .ge(PostEntity::getCreateTime, startTime)
                .list();
    }

    @Override
    public List<Long> listHotPostIds(java.time.LocalDateTime startTime, int limit) {
        // 查询热门帖子ID列表，按热度分排序（数据库层计算，避免内存排序）
        // 热度分 = like_count + comment_count * 2 + share_count * 3
        // 注意：不使用 .select(PostEntity::getId) 以避免 MyBatisPlus 中 select() + last("ORDER BY") 组合
        // 可能导致 ORDER BY 中的列不在 SELECT 列表中而引发异常的问题
        List<PostEntity> posts = lambdaQuery()
                .eq(PostEntity::getStatus, PostStatusEnum.NORMAL.getValue())
                .ge(PostEntity::getCreateTime, startTime)
                .last("ORDER BY (like_count + comment_count * 2 + share_count * 3) DESC LIMIT " + limit)
                .list();

        return posts.stream()
                .map(PostEntity::getId)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public Map<Long, Integer> countPostsByUserIds(List<Long> userIds) {
        // 防御性校验：用户ID列表为空时直接返回空Map
        if (userIds == null || userIds.isEmpty()) {
            return new HashMap<>();
        }

        // 先将所有传入的 userId 初始化为 0，保证从未发帖的用户也有默认值
        // 这样调用方拿到的 Map 包含全量 userId，无需 getOrDefault 兜底
        Map<Long, Integer> result = new HashMap<>();
        userIds.forEach(uid -> result.put(uid, 0));

        // 查询指定用户ID范围内的所有帖子，只取 userId 字段，避免查询多余列
        List<PostEntity> posts = lambdaQuery()
                .in(PostEntity::getUserId, userIds)
                .select(PostEntity::getUserId)
                .list();

        // 按 userId 分组计数，覆盖上面的默认值 0
        // 从未发帖的用户在 posts 中不存在，其对应 key 保持初始的 0
        posts.forEach(post -> result.merge(post.getUserId(), 1, Integer::sum));

        return result;
    }
}

