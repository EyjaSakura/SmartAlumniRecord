package com.szu.alumni.component.repository.dao.relation.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.relation.UserFollowEntity;
import com.szu.alumni.component.repository.dao.relation.UserFollowDao;
import com.szu.alumni.component.repository.mapper.UserFollowMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户关注表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class UserFollowDaoImpl extends ServiceImpl<UserFollowMapper, UserFollowEntity> implements UserFollowDao {
    
    @Override
    public boolean existsByFollowerIdAndFolloweeId(Long followerId, Long followeeId) {
        // 判断是否关注
        return lambdaQuery()
                .eq(UserFollowEntity::getFollowerId, followerId)
                .eq(UserFollowEntity::getFolloweeId, followeeId)
                .exists();
    }
    
    @Override
    public boolean deleteByFollowerIdAndFolloweeId(Long followerId, Long followeeId) {
        // 取消关注
        return lambdaUpdate()
                .eq(UserFollowEntity::getFollowerId, followerId)
                .eq(UserFollowEntity::getFolloweeId, followeeId)
                .remove();
    }
    
    @Override
    public List<Long> listFolloweeIdsByFollowerId(Long followerId) {
        // 查询关注列表
        return lambdaQuery()
                .eq(UserFollowEntity::getFollowerId, followerId)
                .orderByDesc(UserFollowEntity::getCreateTime)
                .list()
                .stream()
                .map(UserFollowEntity::getFolloweeId)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Long> listFollowerIdsByFolloweeId(Long followeeId) {
        // 查询粉丝列表
        return lambdaQuery()
                .eq(UserFollowEntity::getFolloweeId, followeeId)
                .orderByDesc(UserFollowEntity::getCreateTime)
                .list()
                .stream()
                .map(UserFollowEntity::getFollowerId)
                .collect(Collectors.toList());
    }
}

