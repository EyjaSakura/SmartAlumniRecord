package com.szu.alumni.application.community.service.score;

import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.score.request.UserScoreLogPageRequest;
import com.szu.alumni.component.common.dto.score.response.ScoreLogPageResponse;
import com.szu.alumni.component.common.dto.score.response.UserScoreSummaryResponse;

/**
 * 社区端用户积分服务
 *
 * @author SmartAlumniRecord
 */
public interface UserScoreService {

    /**
     * 查询当前用户积分汇总
     *
     * @return 用户积分汇总
     */
    UserScoreSummaryResponse getMyScoreSummary();

    /**
     * 分页查询当前用户积分流水
     *
     * @param request 分页请求
     * @return 分页流水
     */
    PageResult<ScoreLogPageResponse> pageMyScoreLogs(UserScoreLogPageRequest request);
}

