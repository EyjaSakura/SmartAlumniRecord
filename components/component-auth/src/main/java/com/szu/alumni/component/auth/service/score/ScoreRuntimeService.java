package com.szu.alumni.component.auth.service.score;

import com.szu.alumni.component.common.entity.score.ScoreRuleEntity;

/**
 * 积分运行时服务
 * 负责积分规则查询、限次校验、余额校验和积分落账。
 *
 * @author SmartAlumniRecord
 */
public interface ScoreRuntimeService {

    /**
     * 查询启用状态的积分规则
     *
     * @param actionCode 行为标识
     * @return 积分规则
     */
    ScoreRuleEntity getEnabledRule(String actionCode);

    /**
     * 判断是否达到次数上限
     *
     * @param userId 用户ID
     * @param actionCode 行为标识
     * @param limitType 限制类型
     * @param dailyMaxTimes 每日最大次数
     * @return 是否超限
     */
    boolean isLimitExceeded(Long userId, String actionCode, Integer limitType, Integer dailyMaxTimes);

    /**
     * 校验减分前余额是否充足
     *
     * @param userId 用户ID
     * @param score 规则分值（负数表示减分）
     */
    void checkDeductAvailableScore(Long userId, Integer score);

    /**
     * 执行积分变更并记录流水（使用规则表固定分值）
     *
     * @param userId 用户ID
     * @param scoreRule 积分规则
     * @param relationId 关联业务ID
     * @param remark 流水备注
     */
    void applyScoreChange(Long userId, ScoreRuleEntity scoreRule, Long relationId, String remark);

    /**
     * 执行积分变更并记录流水，支持本次金额覆盖规则分值（打赏/积分贴等动态金额场景）
     *
     * @param userId 用户ID
     * @param scoreRule 积分规则（提供 actionCode、限次等；score 可为占位分值）
     * @param relationId 关联业务ID
     * @param remark 流水备注
     * @param changeScoreOverride 本次变动分值；为 null 时使用规则表 score；非 null 时覆盖规则分值（不能为 0，符号须与规则一致）
     */
    void applyScoreChange(Long userId, ScoreRuleEntity scoreRule, Long relationId, String remark, Integer changeScoreOverride);
}

