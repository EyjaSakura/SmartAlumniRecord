package com.szu.alumni.component.repository.dao.post;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.post.PostReviewEntity;

import java.util.List;

/**
 * 帖子审核表的数据库访问接口
 * 
 * <p>功能说明：
 * <ul>
 *   <li>管理帖子审核记录的增删改查</li>
 *   <li>支持按帖子ID查询所有审核记录</li>
 *   <li>按时间顺序展示审核历史</li>
 * </ul>
 * 
 * @author SZU Alumni Team
 */
public interface PostReviewDao extends IService<PostReviewEntity> {
    
    /**
     * 根据帖子ID查询所有审核记录
     * 
     * @param postId 帖子ID
     * @return 审核记录列表（按创建时间升序，显示审核时间线）
     */
    List<PostReviewEntity> listByPostId(Long postId);
    
    /**
     * 根据帖子ID查询最新的审核记录
     * 
     * @param postId 帖子ID
     * @return 最新的审核记录
     */
    PostReviewEntity getLatestByPostId(Long postId);
}

