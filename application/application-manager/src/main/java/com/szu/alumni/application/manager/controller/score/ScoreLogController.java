package com.szu.alumni.application.manager.controller.score;

import com.szu.alumni.application.manager.service.score.ScoreLogService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.score.request.ScoreLogPagesRequest;
import com.szu.alumni.component.common.dto.score.response.ScoreLogPageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台积分流水管理 Controller
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/manager/score-log")
@RequiredArgsConstructor
@Tag(name = "后台积分流水管理", description = "后台积分流水管理接口")
public class ScoreLogController {

    private final ScoreLogService scoreLogService;

    /**
     * 分页查询积分流水
     * 
     * @param request 查询条件
     * @return 分页结果
     */
    @PostMapping("/page")
    @Operation(summary = "分页查询积分流水")
    public PageResult<ScoreLogPageResponse> pageScoreLogs(@RequestBody ScoreLogPagesRequest request) {
        return scoreLogService.pageScoreLogs(request);
    }

}
