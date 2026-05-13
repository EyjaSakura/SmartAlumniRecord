package com.szu.alumni.application.manager.service.score;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.score.request.ScoreLogPagesRequest;
import com.szu.alumni.component.common.dto.score.response.ScoreLogPageResponse;
import com.szu.alumni.component.common.entity.score.ScoreLogEntity;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 积分流水服务接口
 * 
 * @author SmartAlumniRecord
 */
public interface ScoreLogService {

    /**
     * 分页查询积分流水（管理员）
     * 
     * @param request 查询条件
     * @return 分页结果
     */
    PageResult<ScoreLogPageResponse> pageScoreLogs(ScoreLogPagesRequest request);

}
