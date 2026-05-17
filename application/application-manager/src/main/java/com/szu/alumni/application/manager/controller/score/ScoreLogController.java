package com.szu.alumni.application.manager.controller.score;

import com.szu.alumni.application.manager.service.score.ScoreLogService;
import com.szu.alumni.component.aop.annotation.ScoreOperation;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.score.request.ManualScoreOperationRequest;
import com.szu.alumni.component.common.dto.score.request.ScoreLogPagesRequest;
import com.szu.alumni.component.common.dto.score.response.ScoreLogPageResponse;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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
        // 调用服务层分页查询积分流水
        return scoreLogService.pageScoreLogs(request);
    }

    /**
     * 后台手工触发积分变更
     * 注：实际积分校验与落账由 ScoreOperationAspect 在权限校验后统一执行。
     *
     * @param request 手工积分请求
     * @return 操作结果
     */
    @PostMapping("/operate")
    @Operation(summary = "后台手工触发积分变更")
    @RequirePermission("score-log:operate")
    @ScoreOperation("manual_adjust")
    public Result<Boolean> operateScore(@Valid @RequestBody ManualScoreOperationRequest request) {
        // 此处仅返回业务成功，积分逻辑由切面在方法成功后执行
        return Result.success(Boolean.TRUE);
    }

}
