package com.szu.alumni.component.repository.dao.relation;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.relation.UserFollowEntity;

import java.util.List;

/**
 * 用户关注表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface UserFollowDao extends IService<UserFollowEntity> {
    
    /**
     * 判断是否关注
     * 
     * @param followerId 关注者ID
     * @param followeeId 被关注者ID
     * @return 是否关注
     */
    boolean existsByFollowerIdAndFolloweeId(Long followerId, Long followeeId);
    
    /**
     * 取消关注
     * 
     * @param followerId 关注者ID
     * @param followeeId 被关注者ID
     * @return 是否成功
     */
    boolean deleteByFollowerIdAndFolloweeId(Long followerId, Long followeeId);
    
    /**
     * 查询关注列表
     * 
     * @param followerId 关注者ID
     * @return 被关注者ID列表
     */
    List<Long> listFolloweeIdsByFollowerId(Long followerId);
    
    /**
     * 查询粉丝列表
     * 
     * @param followeeId 被关注者ID
     * @return 关注者ID列表
     */
    List<Long> listFollowerIdsByFolloweeId(Long followeeId);
}

