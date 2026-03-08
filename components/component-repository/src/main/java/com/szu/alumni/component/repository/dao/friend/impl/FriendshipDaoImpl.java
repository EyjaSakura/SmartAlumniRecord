package com.szu.alumni.component.repository.dao.friend.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.friend.FriendshipEntity;
import com.szu.alumni.component.repository.dao.friend.FriendshipDao;
import com.szu.alumni.component.repository.mapper.FriendshipMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 11:06
 */
@Service
public class FriendshipDaoImpl extends ServiceImpl<FriendshipMapper, FriendshipEntity> implements FriendshipDao {
    /**
     * 获取好友列表
     *
     * @param userId 用户ID
     * @return 好友列表
     */
    @Override
    public List<FriendshipEntity> getFriendList(Long userId) {
        return lambdaQuery()
                .eq(FriendshipEntity::getUserId, userId)
                .list();
    }

    /**
     * 获取好友关系
     *
     * @param userId     用户ID
     * @param receiverId 接收方ID
     * @return 好友关系
     */
    @Override
    public FriendshipEntity getShip(Long userId, Long receiverId) {
        return lambdaQuery()
                .select(FriendshipEntity::getId)
                .eq(FriendshipEntity::getUserId, userId)
                .eq(FriendshipEntity::getFriendId, receiverId)
                .one();
    }
}
