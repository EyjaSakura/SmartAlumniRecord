package com.szu.alumni.application.manager.controller.score;

import com.szu.alumni.application.manager.service.score.ScoreRuleService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.score.request.CreateScoreRuleRequest;
import com.szu.alumni.component.common.dto.score.request.ScoreRulePagesRequest;
import com.szu.alumni.component.common.dto.score.request.UpdateScoreRuleRequest;
import com.szu.alumni.component.common.dto.score.response.ScoreRuleDictResponse;
import com.szu.alumni.component.common.dto.score.response.ScoreRulePageResponse;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 后台积分配置管理 Controller
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/manager/score-rule")
@RequiredArgsConstructor
@Tag(name = "后台积分配置管理", description = "后台积分配置管理接口")
public class ScoreRuleController {

    private final ScoreRuleService scoreRuleService;

    /**
     * 获取积分配置分页
     * 
     * @param request 分页查询条件
     * @return 分页结果
     */
    @PostMapping("/page")
    @Operation(summary = "获取积分配置分页", description = "获取积分配置分页")
    public Result<PageResult<ScoreRulePageResponse>> getScoreRulePages(@RequestBody ScoreRulePagesRequest request) {
        // 调用服务层执行积分配置分页查询
        return Result.success(scoreRuleService.getScoreRulePages(request));
    }

    /**
     * 添加积分规则
     * score 字段规则：正数为加分，负数为减分，0 不允许
     * 
     * @param request 创建积分规则请求
     * @return 操作结果
     */
    @PostMapping
    @Operation(summary = "添加积分规则", description = "添加积分规则")
    @RequirePermission("score-rule:add")
    public Result<Boolean> saveScoreRule(@Valid @RequestBody CreateScoreRuleRequest request) {
        // 调用服务层保存积分规则
        return Result.status(scoreRuleService.saveScoreRule(request));
    }

    /**
     * 修改积分规则
     * score 字段规则：正数为加分，负数为减分，0 不允许
     * 
     * @param request 更新积分规则请求
     * @return 操作结果
     */
    @PutMapping
    @Operation(summary = "修改积分规则", description = "修改积分规则")
    @RequirePermission("score-rule:update")
    public Result<Boolean> updateScoreRule(@Valid @RequestBody UpdateScoreRuleRequest request) {
        // 调用服务层更新积分规则
        return Result.status(scoreRuleService.updateScoreRule(request));
    }

    /**
     * 删除积分规则
     * 
     * @param id 积分规则 ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除积分规则", description = "删除积分规则")
    @RequirePermission("score-rule:delete")
    public Result<Boolean> deleteScoreRule(@PathVariable Long id) {
        // 调用服务层删除积分规则
        return Result.status(scoreRuleService.deleteScoreRule(id));
    }

    /**
     * 获取所有的积分规则 标识-名称字典
     * @return 积分规则标识-名称字典
     */
    @GetMapping("/dict")
    @Operation(summary = "获取所有的积分规则标识 - 名称字典", description = "获取所有的积分规则标识 - 名称字典")
    public Result<List<ScoreRuleDictResponse>> getScoreRuleDict() {
        // 调用服务层查询积分规则字典
        return Result.success(scoreRuleService.getScoreRuleDict());
    }
}
