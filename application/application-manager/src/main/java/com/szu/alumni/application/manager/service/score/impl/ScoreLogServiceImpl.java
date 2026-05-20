package com.szu.alumni.application.manager.service.score.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.manager.service.score.ScoreLogService;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.score.request.ScoreLogPagesRequest;
import com.szu.alumni.component.common.dto.score.response.ScoreLogPageResponse;
import com.szu.alumni.component.common.entity.score.ScoreLogEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.repository.dao.score.ScoreLogDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 积分流水服务实现类
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScoreLogServiceImpl implements ScoreLogService {

    private final ScoreLogDao scoreLogDao;
    private final UserDao userDao;

    @Override
    public PageResult<ScoreLogPageResponse> pageScoreLogs(ScoreLogPagesRequest request) {

        // 第一优先级：如果存在 userId，直接使用
        List<Long> userIds = null;
        if (request.getUserId() != null) {
            userIds = Collections.singletonList(request.getUserId());
        } else if (StrUtil.isNotBlank(request.getRealName()) || StrUtil.isNotBlank(request.getPhone())) {
            // 第二优先级：根据真实姓名或手机号查询 userId
            userIds = userDao.getListByRealNameOrPhone(request.getRealName(), request.getPhone()).stream()
                    .map(UserEntity::getId)
                    .toList();
        }
        Page<ScoreLogEntity> page = scoreLogDao.pageScoreLogs(request, userIds);
        List<ScoreLogEntity> scoreLogs = page.getRecords();
        
        if (CollUtil.isEmpty(scoreLogs)) {
            return new PageResult<>(Collections.emptyList(), 0L, page.getCurrent(), page.getSize());
        }

        // 收集所有需要查询的用户 ID（评论者）
        Set<Long> logUserIds = scoreLogs.stream()
                .map(ScoreLogEntity::getUserId)
                .collect(Collectors.toSet());

        // 批量获取用户信息
        Map<Long, UserEntity> userMap = getUserMap(logUserIds);
        
        // 转换为响应对象
        List<ScoreLogPageResponse> records = scoreLogs.stream()
                .map(scoreLog -> buildResponse(scoreLog, userMap))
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
     * @param entity 积分流水实体
     * @param userMap 用户信息 Map
     * @return 响应对象
     */
    private ScoreLogPageResponse buildResponse(ScoreLogEntity entity, Map<Long, UserEntity> userMap) {
        ScoreLogPageResponse response = ScoreLogPageResponse.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .actionCode(entity.getActionCode())
                .changeScore(entity.getChangeScore())
                .afterScore(entity.getAfterScore())
                .relationId(entity.getRelationId())
                .logType(entity.getLogType())
                .remark(entity.getRemark())
                .createTime(entity.getCreateTime())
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
