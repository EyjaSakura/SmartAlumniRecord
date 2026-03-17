package com.szu.alumni.component.repository.dao.friend;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.friend.FriendshipEntity;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/1/16 11:04
 */
public interface FriendshipDao extends IService<FriendshipEntity> {

    /**
     * 获取好友列表
     * @return
     */
    List<FriendshipEntity> getFriendList(Long userId);

    /**
     * 获取好友关系
     * @param userId 用户ID
     * @param receiverId 接收方ID
     * @return 好友关系
     */
    FriendshipEntity getShip(Long userId, Long receiverId);
}
