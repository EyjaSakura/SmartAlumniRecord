package com.szu.alumni.application.manager.service.score.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.manager.service.score.UserScoreService;
import com.szu.alumni.component.aop.annotation.Log;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.score.request.UserScorePagesRequest;
import com.szu.alumni.component.common.dto.score.response.UserScorePageResponse;
import com.szu.alumni.component.common.entity.score.ScoreLogEntity;
import com.szu.alumni.component.common.entity.score.UserScoreEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.repository.dao.score.ScoreLogDao;
import com.szu.alumni.component.repository.dao.score.UserScoreDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户积分服务实现类
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserScoreServiceImpl implements UserScoreService {

    private final UserScoreDao userScoreDao;
    private final UserDao userDao;

    @Override
    public PageResult<UserScorePageResponse> pageUserScores(UserScorePagesRequest request) {
        // 根据真实姓名或手机号查询 userId
        List<Long> userIds = null;
        if (StrUtil.isNotBlank(request.getRealName()) || StrUtil.isNotBlank(request.getPhone())) {
            userIds = userDao.getListByRealNameOrPhone(request.getRealName(), request.getPhone()).stream()
                    .map(UserEntity::getId)
                    .toList();
        }
        Page<UserScoreEntity> page = userScoreDao.getPages(request, userIds);
        List<UserScoreEntity> userScores = page.getRecords();
        
        if (CollUtil.isEmpty(userScores)) {
            return new PageResult<>(Collections.emptyList(), 0L, page.getCurrent(), page.getSize());
        }

        // 收集所有需要查询的用户 ID
        Set<Long> scoreUserIds = userScores.stream()
                .map(UserScoreEntity::getUserId)
                .collect(Collectors.toSet());

        // 批量获取用户信息
        Map<Long, UserEntity> userMap = getUserMap(scoreUserIds);
        log.info("获取用户信息: {}", userMap);
        
        // 转换为响应对象
        List<UserScorePageResponse> records = userScores.stream()
                .map(userScore -> buildResponse(userScore, userMap))
                .collect(Collectors.toList());
        
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * 批量获取用户信息
     * 
     * @param userIds 用户 ID 集合
     * @return 用户信息 Map
     */
    private Map<Long, UserEntity> getUserMap(Set<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        
        // 批量查询用户信息
        List<UserEntity> users = userDao.getListByIds(new ArrayList<>(userIds));
        
        // 转换为 Map
        return users.stream()
                .collect(Collectors.toMap(UserEntity::getId, user -> user));
    }

    /**
     * 构建响应对象
     * 
     * @param entity 用户积分实体
     * @param userMap 用户信息 Map
     * @return 响应对象
     */
    private UserScorePageResponse buildResponse(UserScoreEntity entity, Map<Long, UserEntity> userMap) {
        UserScorePageResponse response = UserScorePageResponse.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .availableScore(entity.getAvailableScore())
                .totalIncome(entity.getTotalIncome())
                .totalExpend(entity.getTotalExpend())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .build();
        
        // 填充用户信息
        if (userMap.containsKey(entity.getUserId())) {
            UserEntity user = userMap.get(entity.getUserId());
            response.setRealName(user.getRealName());
            response.setPhone(user.getPhone());
        }
        
        return response;
    }
}
