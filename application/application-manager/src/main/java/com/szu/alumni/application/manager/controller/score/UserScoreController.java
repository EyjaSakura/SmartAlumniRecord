package com.szu.alumni.application.manager.controller.score;

import com.szu.alumni.application.manager.service.score.UserScoreService;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.score.request.UserScorePagesRequest;
import com.szu.alumni.component.common.dto.score.response.UserScorePageResponse;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台用户积分管理 Controller
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/manager/score-user")
@RequiredArgsConstructor
@Tag(name = "后台用户积分明细管理", description = "后台用户积分明细管理接口")
public class UserScoreController {

    private final UserScoreService userScoreService;

    /**
     * 分页查询用户积分
     * 
     * @param request 查询条件
     * @return 分页结果
     */
    @PostMapping("/page")
    @Operation(summary = "分页查询用户积分", description = "分页查询用户积分")
    public Result<PageResult<UserScorePageResponse>> pageUserScores(@RequestBody UserScorePagesRequest request) {
        return Result.success(userScoreService.pageUserScores(request));
    }
}
