package com.szu.alumni.application.community.service.score.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.community.service.score.UserScoreService;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.score.request.ScoreLogPagesRequest;
import com.szu.alumni.component.common.dto.score.request.UserScoreLogPageRequest;
import com.szu.alumni.component.common.dto.score.response.ScoreLogPageResponse;
import com.szu.alumni.component.common.dto.score.response.UserScoreSummaryResponse;
import com.szu.alumni.component.common.entity.score.ScoreLogEntity;
import com.szu.alumni.component.common.entity.score.UserScoreEntity;
import com.szu.alumni.component.repository.dao.score.ScoreLogDao;
import com.szu.alumni.component.repository.dao.score.UserScoreDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 社区端用户积分服务实现
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserScoreServiceImpl implements UserScoreService {

    private final UserScoreDao userScoreDao;
    private final ScoreLogDao scoreLogDao;

    /**
     * 查询当前用户积分汇总
     *
     * @return 用户积分汇总
     */
    @Override
    public UserScoreSummaryResponse getMyScoreSummary() {
        // 读取当前登录用户ID
        Long currentUserId = UserContextHolder.getUserId();
        // 未登录直接拦截
        AssertUtil.notNull(currentUserId, ResultCode.NO_LOGIN);
        // 初始化并查询当前用户积分账户
        UserScoreEntity userScore = userScoreDao.initAccountIfAbsent(currentUserId);
        // 构建并返回积分汇总响应
        return UserScoreSummaryResponse.builder()
                .userId(currentUserId)
                .availableScore(userScore.getAvailableScore())
                .totalIncome(userScore.getTotalIncome())
                .totalExpend(userScore.getTotalExpend())
                .build();
    }

    /**
     * 分页查询当前用户积分流水
     *
     * @param request 分页请求
     * @return 分页流水
     */
    @Override
    public PageResult<ScoreLogPageResponse> pageMyScoreLogs(UserScoreLogPageRequest request) {
        // 读取当前登录用户ID
        Long currentUserId = UserContextHolder.getUserId();
        // 未登录直接拦截
        AssertUtil.notNull(currentUserId, ResultCode.NO_LOGIN);

        // 兼容空分页参数，给默认值避免空指针
        Integer current = request.getCurrent() == null || request.getCurrent() <= 0 ? 1 : request.getCurrent();
        Integer size = request.getSize() == null || request.getSize() <= 0 ? 10 : request.getSize();

        // 复用已有DAO查询模型，转换为通用积分流水分页请求
        ScoreLogPagesRequest scoreLogPagesRequest = new ScoreLogPagesRequest();
        scoreLogPagesRequest.setCurrent(current);
        scoreLogPagesRequest.setSize(size);
        scoreLogPagesRequest.setActionCode(request.getActionCode());
        scoreLogPagesRequest.setLogType(request.getLogType());
        scoreLogPagesRequest.setStartTime(request.getStartTime());
        scoreLogPagesRequest.setEndTime(request.getEndTime());

        // 调用DAO分页查询当前用户积分流水
        Page<ScoreLogEntity> page = scoreLogDao.pageUserScoreLogs(scoreLogPagesRequest, currentUserId);
        // 将实体列表转换为响应DTO列表
        List<ScoreLogPageResponse> records = page.getRecords().stream()
                .map(this::toScoreLogPageResponse)
                .toList();

        // 返回分页响应
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * 积分流水实体转分页响应DTO
     *
     * @param entity 积分流水实体
     * @return 分页响应DTO
     */
    private ScoreLogPageResponse toScoreLogPageResponse(ScoreLogEntity entity) {
        // 构建并返回积分流水响应
        return ScoreLogPageResponse.builder()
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
    }
}

