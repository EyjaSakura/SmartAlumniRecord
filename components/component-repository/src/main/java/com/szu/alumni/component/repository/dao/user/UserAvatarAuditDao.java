package com.szu.alumni.component.repository.dao.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.user.UserAvatarAuditEntity;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/4/23 18:17
 */
public interface UserAvatarAuditDao extends IService<UserAvatarAuditEntity> {
    /**
     * 根据用户ID获取用户头像审核记录
     * @param userId 用户ID
     * @return 用户头像审核记录
     */
    UserAvatarAuditEntity getByUserId(Long userId);
}
