package com.szu.alumni.application.manager.service.score;

import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.score.request.UserScorePagesRequest;
import com.szu.alumni.component.common.dto.score.response.UserScorePageResponse;
import com.szu.alumni.component.common.entity.score.UserScoreEntity;

import java.util.List;

/**
 * 后台用户积分服务接口
 * 
 * @author SmartAlumniRecord
 */
public interface UserScoreService {
    
    /**
     * 分页查询用户积分
     * 
     * @param request 查询条件
     * @return 分页结果
     */
    PageResult<UserScorePageResponse> pageUserScores(UserScorePagesRequest request);

}
