package com.szu.alumni.application.community.controller.score;

import com.szu.alumni.application.community.service.score.UserScoreService;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.score.request.UserScoreLogPageRequest;
import com.szu.alumni.component.common.dto.score.response.ScoreLogPageResponse;
import com.szu.alumni.component.common.dto.score.response.UserScoreSummaryResponse;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 社区端个人积分控制器
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/community/score")
@Tag(name = "社区个人积分", description = "社区端个人积分相关接口")
public class ScoreController {

    private final UserScoreService userScoreService;

    /**
     * 查询当前用户积分汇总
     *
     * @return 用户积分汇总
     */
    @GetMapping("/my")
    @Operation(summary = "查询个人积分汇总", description = "查询当前登录用户的可用积分与累计积分信息")
    public Result<UserScoreSummaryResponse> getMyScoreSummary() {
        // 调用服务层查询当前用户积分汇总
        UserScoreSummaryResponse summaryResponse = userScoreService.getMyScoreSummary();
        // 返回成功响应
        return Result.success(summaryResponse);
    }

    /**
     * 分页查询当前用户积分流水
     *
     * @param request 查询条件
     * @return 积分流水分页结果
     */
    @PostMapping("/my/log/page")
    @Operation(summary = "分页查询个人积分流水", description = "分页查询当前登录用户积分流水，支持按行为、类型、时间筛选")
    public Result<PageResult<ScoreLogPageResponse>> pageMyScoreLogs(@Valid @RequestBody UserScoreLogPageRequest request) {
        // 调用服务层分页查询当前用户积分流水
        PageResult<ScoreLogPageResponse> pageResult = userScoreService.pageMyScoreLogs(request);
        // 返回成功响应
        return Result.success(pageResult);
    }
}

