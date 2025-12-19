package com.szu.alumni.component.repository.dao.auth;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.dto.auth.QueryIdentityRequestDto;
import com.szu.alumni.component.common.dto.auth.request.AuthRequestsPageRequest;
import com.szu.alumni.component.common.entity.auth.AuthRequestEntity;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/11 10:55
 */
public interface AuthRequestDao extends IService<AuthRequestEntity> {
    /**
     * 根据用户ID获取认证请求列表
     *
     * @param userId 用户ID
     * @return 认证请求列表
     */
    List<AuthRequestEntity> getAuthRequestListByUserId(Long userId);

    /**
     * 分页获取认证请求列表
     * @param dto 分页请求
     * @return 认证请求列表
     */
    Page<AuthRequestEntity> getAuthRequestsPage(QueryIdentityRequestDto dto);
}
