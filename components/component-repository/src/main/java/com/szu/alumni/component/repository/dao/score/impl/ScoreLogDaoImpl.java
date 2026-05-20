package com.szu.alumni.component.repository.dao.score.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.dto.score.request.ScoreLogPagesRequest;
import com.szu.alumni.component.common.entity.score.ScoreLogEntity;
import com.szu.alumni.component.repository.dao.score.ScoreLogDao;
import com.szu.alumni.component.repository.mapper.ScoreLogMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 积分流水表的数据库访问接口实现
 * 
 * @author SmartAlumniRecord
 */
@Service
public class ScoreLogDaoImpl extends ServiceImpl<ScoreLogMapper, ScoreLogEntity> implements ScoreLogDao {

    /**
     * 分页查询积分流水（管理员）
     *
     * @param request 查询条件
     * @return 分页结果
     */
    @Override
    public Page<ScoreLogEntity> pageScoreLogs(ScoreLogPagesRequest request, List<Long> userIds) {
        return lambdaQuery()
                .in(userIds != null && !userIds.isEmpty(),ScoreLogEntity::getUserId, userIds)
                .eq(request.getActionCode() != null && StrUtil.isNotBlank(request.getActionCode()),
                        ScoreLogEntity::getActionCode, request.getActionCode())
                .eq(request.getLogType() != null, ScoreLogEntity::getLogType, request.getLogType())
                .between(request.getStartTime() != null && request.getEndTime() != null,
                        ScoreLogEntity::getCreateTime, request.getStartTime(), request.getEndTime())
                .orderByDesc(ScoreLogEntity::getCreateTime)
                .page(new Page<>(request.getCurrent(), request.getSize()));
    }

    /**
     * 分页查询个人积分流水（用户）
     *
     * @param request 积分流水查询参数
     * @param userId
     * @return 分页结果
     */
    @Override
    public Page<ScoreLogEntity> pageUserScoreLogs(ScoreLogPagesRequest request, Long userId) {
        return lambdaQuery()
                .eq(userId != null, ScoreLogEntity::getUserId, userId)
                .eq(request.getActionCode() != null && StrUtil.isNotBlank(request.getActionCode()),
                        ScoreLogEntity::getActionCode, request.getActionCode())
                .eq(request.getLogType() != null, ScoreLogEntity::getLogType, request.getLogType())
                .between(request.getStartTime() != null && request.getEndTime() != null,
                        ScoreLogEntity::getCreateTime, request.getStartTime(), request.getEndTime())
                .orderByDesc(ScoreLogEntity::getCreateTime)
                .page(new Page<>(request.getCurrent(), request.getSize()));
    }

    @Override
    public long countByUserActionAndTimeRange(Long userId, String actionCode, LocalDateTime start, LocalDateTime end) {
        return lambdaQuery()
                .eq(ScoreLogEntity::getUserId, userId)
                .eq(ScoreLogEntity::getActionCode, actionCode)
                .ge(ScoreLogEntity::getCreateTime, start)
                .le(ScoreLogEntity::getCreateTime, end)
                .count();
    }

    @Override
    public long countByUserAndAction(Long userId, String actionCode) {
        return lambdaQuery()
                .eq(ScoreLogEntity::getUserId, userId)
                .eq(ScoreLogEntity::getActionCode, actionCode)
                .count();
    }
}
