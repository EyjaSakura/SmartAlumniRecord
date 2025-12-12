package com.szu.alumni.component.repository.dao.auth.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.dto.auth.request.AuthRequestsPageRequest;
import com.szu.alumni.component.common.entity.auth.AuthRequestEntity;
import com.szu.alumni.component.repository.dao.auth.AuthRequestDao;
import com.szu.alumni.component.repository.mapper.AuthRequestMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2025/12/11 10:55
 */
@Service
public class AuthRequestDaoImpl extends ServiceImpl<AuthRequestMapper, AuthRequestEntity> implements AuthRequestDao {
    /**
     * 根据用户ID获取认证请求列表
     *
     * @param userId 用户ID
     * @return 认证请求列表
     */
    @Override
    public List<AuthRequestEntity> getAuthRequestListByUserId(Long userId) {
        return lambdaQuery()
                .eq(AuthRequestEntity::getUserId, userId)
                .list();
    }

    /**
     * 分页获取认证请求列表
     *
     * @param request 分页请求
     * @return 认证请求列表
     */
    @Override
    public Page<AuthRequestEntity> getAuthRequestsPage(AuthRequestsPageRequest request) {
        return lambdaQuery()
                .eq(StrUtil.isNotBlank(request.getStatus()), AuthRequestEntity::getStatus, request.getStatus())
                .eq(request.getIdentity() != null, AuthRequestEntity::getIdentity, request.getIdentity())
                .orderByDesc(AuthRequestEntity::getCreateTime)
                .page(new Page<>(request.getCurrent(), request.getSize()));
    }
}
