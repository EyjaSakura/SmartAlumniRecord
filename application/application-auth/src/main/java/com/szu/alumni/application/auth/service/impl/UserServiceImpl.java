package com.szu.alumni.application.auth.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.auth.service.UserService;
import com.szu.alumni.component.common.dto.role.response.RoleResponse;
import com.szu.alumni.component.common.dto.user.request.UserPagesRequest;
import com.szu.alumni.component.common.entity.role.RoleEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.vo.PageResult;
import com.szu.alumni.component.common.vo.user.UserPageVO;
import com.szu.alumni.component.repository.dao.relation.UserRoleDao;
import com.szu.alumni.component.repository.dao.role.RoleDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户信息服务实现类
 * 提供用户-信息管理相关的业务逻辑
 *
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final UserRoleDao userRoleDao;
    private final RoleDao roleDao;
    @Override
    public PageResult<UserPageVO> getUserPages(UserPagesRequest request) {
        // 调用 UserDao 的分页查询方法
        Page<UserEntity> page = userDao.selectUserPages(request);

        // 获取所有角色
        List<RoleEntity> roleEntityList = roleDao.list();

        // 将 UserEntity 转换为 UserPageVO
        List<UserPageVO> userPageVOList = page.getRecords().stream()
                .map(userEntity -> {
                    UserPageVO vo = new UserPageVO();
                    vo.setId(userEntity.getId());
                    vo.setUsername(userEntity.getUsername());
                    vo.setWxMpCode(userEntity.getWxMpCode());
                    vo.setAvatar(userEntity.getAvatar());
                    vo.setUserType(userEntity.getUserType());
                    // 获取用户角色
                    List<Long> userRoles = userRoleDao.listRoleIdsByUserId(userEntity.getId());
                    List<RoleResponse> roleResponses = roleEntityList.stream()
                            .filter(role -> userRoles.contains(role.getId()))
                            .map(role -> {
                                RoleResponse response = new RoleResponse();
                                response.setId(role.getId());
                                response.setRoleCode(role.getRoleCode());
                                response.setRoleName(role.getRoleName());
                                return response;
                            })
                            .toList();
                    vo.setRoles(roleResponses);
                    return vo;
                })
                .collect(Collectors.toList());

        // 构造返回结果
        return new PageResult<UserPageVO>(userPageVOList, page.getTotal(), page.getCurrent(), page.getSize());

    }
}
