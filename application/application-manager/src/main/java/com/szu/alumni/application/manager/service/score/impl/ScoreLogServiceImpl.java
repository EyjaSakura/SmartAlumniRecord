package com.szu.alumni.application.manager.service.score.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.manager.service.score.ScoreLogService;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.score.request.ScoreLogPagesRequest;
import com.szu.alumni.component.common.dto.score.response.ScoreLogPageResponse;
import com.szu.alumni.component.common.entity.score.ScoreLogEntity;
import com.szu.alumni.component.repository.dao.score.ScoreLogDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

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

        Long userId = null;
        if(StrUtil.isNotBlank(request.getRealName())){
            userId = userDao.getOneByRealName(request.getRealName()).getId();
        }
        Page<ScoreLogEntity> page = scoreLogDao.pageScoreLogs(request,userId);
        
        List<ScoreLogPageResponse> records = page.getRecords().stream()
                .map(this::entityToResponse)
                .toList();
        
        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    /**
     * 实体转 Response
     */
    private ScoreLogPageResponse entityToResponse(ScoreLogEntity entity) {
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
