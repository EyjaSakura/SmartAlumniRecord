package com.szu.alumni.component.repository.dao.auth;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.auth.UserAuthEntity;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/11 10:55
 */
public interface UserAuthDao extends IService<UserAuthEntity> {
    /**
     * 根据用户ID查询认证信息
     * @param userId 用户ID
     * @return 认证信息
     */
    UserAuthEntity getByUserId(Long userId);
}
