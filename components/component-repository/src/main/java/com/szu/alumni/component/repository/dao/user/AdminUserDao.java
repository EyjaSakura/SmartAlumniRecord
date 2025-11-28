package com.szu.alumni.component.repository.dao.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.user.request.AdminUserPagesRequest;
import com.szu.alumni.component.common.entity.user.UserEntity;

/**
 *
 * @Author : Zys
 * @create 2025/11/28 13:17
 */
public interface AdminUserDao extends IService<UserEntity> {
    Page<UserEntity> selectAdminUserPages(AdminUserPagesRequest request);
}
