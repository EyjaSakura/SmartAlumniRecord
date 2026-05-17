package com.szu.alumni.application.manager.service.score.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.manager.service.score.ScoreRuleService;
import com.szu.alumni.component.aop.annotation.Log;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.score.request.CreateScoreRuleRequest;
import com.szu.alumni.component.common.dto.score.request.ScoreRulePagesRequest;
import com.szu.alumni.component.common.dto.score.request.UpdateScoreRuleRequest;
import com.szu.alumni.component.common.dto.score.response.ScoreRuleDictResponse;
import com.szu.alumni.component.common.dto.score.response.ScoreRulePageResponse;
import com.szu.alumni.component.common.entity.score.ScoreRuleEntity;
import com.szu.alumni.component.repository.dao.score.ScoreRuleDao;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 积分规则服务实现类
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScoreRuleServiceImpl implements ScoreRuleService {

    private final ScoreRuleDao scoreRuleDao;

    @Override
    public PageResult<ScoreRulePageResponse> getScoreRulePages(ScoreRulePagesRequest request) {
        Page<ScoreRuleEntity> page = scoreRuleDao.lambdaQuery()
                .eq(request.getStatus() != null, ScoreRuleEntity::getStatus, request.getStatus())
                .eq(request.getLimitType() != null, ScoreRuleEntity::getLimitType, request.getLimitType())
                .like(StrUtil.isNotBlank(request.getActionName()), ScoreRuleEntity::getActionName, request.getActionName())
                .orderByAsc(ScoreRuleEntity::getSort)
                .page(new Page<>(request.getCurrent(), request.getSize()));

        List<ScoreRulePageResponse> records = page.getRecords().stream()
                .map(this::entityToResponse)
                .toList();

        return new PageResult<>(records, page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public ScoreRuleEntity getScoreRuleById(Long id) {
        ScoreRuleEntity scoreRule = scoreRuleDao.getById(id);
        AssertUtil.notNull(scoreRule, "积分规则不存在");
        return scoreRule;
    }

    @Override
    public List<ScoreRuleEntity> listEnabled() {
        return scoreRuleDao.listEnabled();
    }

    @Override
    @Log(module = "积分规则管理", action = "保存积分规则", description = "保存积分规则")
    public boolean saveScoreRule(CreateScoreRuleRequest request) {
        // 校验积分规则参数合法性（支持正负分，禁止0分）
        validateScoreRule(request.getScore(), request.getLimitType(), request.getDailyMaxTimes());
        // 检查行为标识是否已存在
        ScoreRuleEntity existRule = scoreRuleDao.getByActionCode(request.getActionCode());
        AssertUtil.isNull(existRule, "行为标识已存在");
        
        ScoreRuleEntity scoreRule = ScoreRuleEntity.builder()
                .actionCode(request.getActionCode())
                .actionName(request.getActionName())
                .score(request.getScore())
                .limitType(request.getLimitType())
                .dailyMaxTimes(request.getDailyMaxTimes())
                .status(request.getStatus())
                .sort(request.getSort())
                .remark(request.getRemark())
                .build();
        
        return scoreRuleDao.save(scoreRule);
    }

    @Override
    @Log(module = "积分规则管理", action = "更新积分规则", description = "更新积分规则")
    public boolean updateScoreRule(UpdateScoreRuleRequest request) {
        // 校验积分规则参数合法性（支持正负分，禁止0分）
        validateScoreRule(request.getScore(), request.getLimitType(), request.getDailyMaxTimes());
        // 查询旧规则，确保更新目标存在
        ScoreRuleEntity existRule = scoreRuleDao.getById(request.getId());
        AssertUtil.notNull(existRule, "积分规则不存在");
        
        ScoreRuleEntity scoreRule = ScoreRuleEntity.builder()
                .actionCode(request.getActionCode())
                .actionName(request.getActionName())
                .score(request.getScore())
                .limitType(request.getLimitType())
                .dailyMaxTimes(request.getDailyMaxTimes())
                .status(request.getStatus())
                .sort(request.getSort())
                .remark(request.getRemark())
                .build();
        scoreRule.setId(request.getId());
        
        return scoreRuleDao.updateById(scoreRule);
    }

    @Override
    @Log(module = "积分规则管理", action = "删除积分规则", description = "删除积分规则")
    public boolean deleteScoreRule(Long id) {
        ScoreRuleEntity existRule = scoreRuleDao.getById(id);
        AssertUtil.notNull(existRule, "积分规则不存在");
        
        return scoreRuleDao.removeById(id);
    }

    @Override
    public List<ScoreRuleDictResponse> getScoreRuleDict() {
        List<ScoreRuleEntity> scoreRules = scoreRuleDao.list();
        return scoreRules.stream()
                .map(rule -> ScoreRuleDictResponse.builder()
                        .actionCode(rule.getActionCode())
                        .actionName(rule.getActionName())
                        .build())
                .toList();
    }

    /**
     * 实体转 Response
     */
    private ScoreRulePageResponse entityToResponse(ScoreRuleEntity entity) {
        ScoreRulePageResponse response = new ScoreRulePageResponse();
        response.setId(entity.getId());
        response.setActionCode(entity.getActionCode());
        response.setActionName(entity.getActionName());
        response.setScore(entity.getScore());
        response.setLimitType(entity.getLimitType());
        response.setDailyMaxTimes(entity.getDailyMaxTimes());
        response.setStatus(entity.getStatus());
        response.setSort(entity.getSort());
        response.setRemark(entity.getRemark());
        response.setCreateTime(entity.getCreateTime());
        response.setUpdateTime(entity.getUpdateTime());
        return response;
    }

    /**
     * 校验积分规则核心参数
     *
     * @param score 积分值（正数加分，负数减分）
     * @param limitType 限制类型
     * @param dailyMaxTimes 每日最大次数
     */
    private void validateScoreRule(Integer score, Integer limitType, Integer dailyMaxTimes) {
        // score 不能为 0，避免出现“无意义规则”
        AssertUtil.isTrue(score != null && score != 0, "积分值不能为0，正数表示加分，负数表示减分");
        // limitType=2 时必须配置有效的每日次数
        if (Integer.valueOf(2).equals(limitType)) {
            AssertUtil.isTrue(dailyMaxTimes != null && dailyMaxTimes > 0, "每日限次模式下，dailyMaxTimes 必须大于0");
        }
    }
}
