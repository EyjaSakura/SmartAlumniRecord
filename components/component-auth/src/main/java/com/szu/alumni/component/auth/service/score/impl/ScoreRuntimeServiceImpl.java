package com.szu.alumni.component.auth.service.score.impl;

import com.szu.alumni.component.auth.service.score.ScoreRuntimeService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.template.CacheAsyncHelper;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.entity.score.ScoreLogEntity;
import com.szu.alumni.component.common.entity.score.ScoreRuleEntity;
import com.szu.alumni.component.common.entity.score.UserScoreEntity;
import com.szu.alumni.component.repository.dao.score.ScoreLogDao;
import com.szu.alumni.component.repository.dao.score.ScoreRuleDao;
import com.szu.alumni.component.repository.dao.score.UserScoreDao;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * 积分运行时服务实现
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ScoreRuntimeServiceImpl implements ScoreRuntimeService {

    private static final Integer LIMIT_TYPE_NONE = 0;
    private static final Integer LIMIT_TYPE_DAILY_ONCE = 1;
    private static final Integer LIMIT_TYPE_DAILY_TIMES = 2;
    private static final Integer LIMIT_TYPE_LIFETIME_ONCE = 3;

    private static final Integer SCORE_LOG_TYPE_REWARD = 1;
    private static final Integer SCORE_LOG_TYPE_DEDUCT = 2;

    private static final DateTimeFormatter DATE_KEY_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final ScoreRuleDao scoreRuleDao;
    private final ScoreLogDao scoreLogDao;
    private final UserScoreDao userScoreDao;
    private final RedisClient redisClient;
    private final CacheAsyncHelper cacheAsyncHelper;

    /**
     * 查询启用状态积分规则
     *
     * @param actionCode 行为标识
     * @return 积分规则
     */
    @Override
    public ScoreRuleEntity getEnabledRule(String actionCode) {
        // 查询启用状态规则，禁用规则直接视为不存在
        return scoreRuleDao.getEnabledByActionCode(actionCode);
    }

    /**
     * 判断是否超出次数限制
     *
     * @param userId 用户ID
     * @param actionCode 行为标识
     * @param limitType 限制类型
     * @param dailyMaxTimes 每日限次
     * @return 是否超限
     */
    @Override
    public boolean isLimitExceeded(Long userId, String actionCode, Integer limitType, Integer dailyMaxTimes) {
        // 无限制直接通过
        if (limitType == null || LIMIT_TYPE_NONE.equals(limitType)) {
            return false;
        }
        // 每日一次：当天已命中 >=1 即超限
        if (LIMIT_TYPE_DAILY_ONCE.equals(limitType)) {
            return getCurrentDailyCount(userId, actionCode) >= 1;
        }
        // 每日限次：当天命中达到上限即超限
        if (LIMIT_TYPE_DAILY_TIMES.equals(limitType)) {
            Integer maxTimesObj = dailyMaxTimes;
            if (maxTimesObj == null || maxTimesObj <= 0) {
                AssertUtil.isTrue(false, "每日限次规则配置异常，dailyMaxTimes 必须大于0");
            }
            if (maxTimesObj == null) {
                return true;
            }
            int maxTimes = maxTimesObj;
            return getCurrentDailyCount(userId, actionCode) >= maxTimes;
        }
        // 终身一次：历史命中 >=1 即超限
        if (LIMIT_TYPE_LIFETIME_ONCE.equals(limitType)) {
            return scoreLogDao.countByUserAndAction(userId, actionCode) >= 1;
        }
        return false;
    }

    /**
     * 校验减分余额
     *
     * @param userId 用户ID
     * @param score 规则分值（负数）
     */
    @Override
    public void checkDeductAvailableScore(Long userId, Integer score) {
        // 仅在减分场景校验余额
        if (score == null || score >= 0) {
            return;
        }
        // 确保积分账户存在
        UserScoreEntity userScore = userScoreDao.initAccountIfAbsent(userId);
        // 校验扣减后余额不能小于0
        AssertUtil.isTrue(userScore.getAvailableScore() + score >= 0, "积分不足，无法执行减分操作");
    }

    /**
     * 执行积分落账并写流水（使用规则表固定分值）
     *
     * @param userId 用户ID
     * @param scoreRule 积分规则
     * @param relationId 关联业务ID
     * @param remark 流水备注
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyScoreChange(Long userId, ScoreRuleEntity scoreRule, Long relationId, String remark) {
        applyScoreChange(userId, scoreRule, relationId, remark, null);
    }

    /**
     * 执行积分落账并写流水，支持本次金额覆盖规则分值
     *
     * @param userId 用户ID
     * @param scoreRule 积分规则
     * @param relationId 关联业务ID
     * @param remark 流水备注
     * @param changeScoreOverride 本次变动分值；null 则使用规则 score
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyScoreChange(Long userId, ScoreRuleEntity scoreRule, Long relationId, String remark,
                                 Integer changeScoreOverride) {
        Integer changeScore = resolveChangeScore(scoreRule, changeScoreOverride);

        // 锁内兜底校验限次，避免并发场景下越界（按实际变动方向判断加/减分）
        boolean exceeded = isLimitExceeded(userId, scoreRule.getActionCode(), scoreRule.getLimitType(), scoreRule.getDailyMaxTimes());
        if (changeScore > 0 && exceeded) {
            log.info("加分规则已超限，本次不记积分: userId={}, actionCode={}", userId, scoreRule.getActionCode());
            return;
        }
        // 减分场景如果超限，直接抛错阻断
        AssertUtil.isTrue(!(changeScore < 0 && exceeded), "减分次数已达上限，无法继续减分");

        // 查询或初始化积分账户
        UserScoreEntity userScore = userScoreDao.initAccountIfAbsent(userId);
        Integer beforeScore = userScore.getAvailableScore();
        Integer afterScore = beforeScore + changeScore;

        // 减分前再次校验余额（锁内二次校验）
        AssertUtil.isTrue(afterScore >= 0, "积分不足，无法执行减分操作");

        // 更新账户可用积分
        userScore.setAvailableScore(afterScore);
        // 更新累计收入/支出
        if (changeScore > 0) {
            userScore.setTotalIncome(userScore.getTotalIncome() + changeScore);
        } else {
            userScore.setTotalExpend(userScore.getTotalExpend() + Math.abs(changeScore));
        }
        // 调用DAO更新积分账户
        boolean accountUpdated = userScoreDao.updateById(userScore);
        AssertUtil.isTrue(accountUpdated, "更新用户积分账户失败");

        // 构建积分流水记录
        ScoreLogEntity scoreLog = ScoreLogEntity.builder()
                .userId(userId)
                .actionCode(scoreRule.getActionCode())
                .changeScore(changeScore)
                .afterScore(afterScore)
                .relationId(relationId == null ? 0L : relationId)
                .logType(changeScore > 0 ? SCORE_LOG_TYPE_REWARD : SCORE_LOG_TYPE_DEDUCT)
                .remark(remark)
                .build();
        // 提交事务后异步写入积分流水，避免主流程被日志写入耗时阻塞
        persistScoreLogAsyncAfterCommit(scoreLog);

        // 写库成功后再更新每日计数，避免失败请求污染限次
        increaseDailyLimitCounter(userId, scoreRule.getActionCode(), scoreRule.getLimitType());
    }

    /**
     * 解析本次实际变动分值：覆盖值优先，否则用规则分值
     */
    private Integer resolveChangeScore(ScoreRuleEntity scoreRule, Integer changeScoreOverride) {
        if (changeScoreOverride == null) {
            AssertUtil.isTrue(scoreRule.getScore() != null && scoreRule.getScore() != 0, "积分规则分值不能为0");
            return scoreRule.getScore();
        }
        AssertUtil.isTrue(changeScoreOverride != 0, "动态积分金额不能为0");
        // 覆盖金额符号须与规则一致，避免打赏扣分规则被传成加分
        if (scoreRule.getScore() != null && scoreRule.getScore() != 0) {
            AssertUtil.isTrue(Integer.signum(changeScoreOverride) == Integer.signum(scoreRule.getScore()),
                    "动态积分金额符号必须与规则一致");
        }
        return changeScoreOverride;
    }

    /**
     * 获取当日计数（优先Redis，Redis无值时回源DB并回填）
     *
     * @param userId 用户ID
     * @param actionCode 行为标识
     * @return 当日计数
     */
    private long getCurrentDailyCount(Long userId, String actionCode) {
        String dateKey = LocalDate.now().format(DATE_KEY_FORMATTER);
        String redisKey = CacheConstants.getScoreDailyLimitKey(userId, actionCode, dateKey);
        // 先读取Redis计数
        Long redisCount = redisClient.get(redisKey, Long.class);
        if (redisCount != null) {
            return redisCount;
        }
        // Redis未命中时回源数据库统计当天流水
        LocalDateTime dayStart = LocalDate.now().atStartOfDay();
        LocalDateTime dayEnd = LocalDate.now().atTime(LocalTime.MAX);
        long dbCount = scoreLogDao.countByUserActionAndTimeRange(userId, actionCode, dayStart, dayEnd);
        // 回填Redis，并设置到次日零点过期
        redisClient.set(redisKey, dbCount, secondsUntilTomorrow());
        return dbCount;
    }

    /**
     * 增加每日计数器
     *
     * @param userId 用户ID
     * @param actionCode 行为标识
     * @param limitType 限制类型
     */
    private void increaseDailyLimitCounter(Long userId, String actionCode, Integer limitType) {
        // 仅每日一次/每日限次场景需要写当日计数
        if (!LIMIT_TYPE_DAILY_ONCE.equals(limitType) && !LIMIT_TYPE_DAILY_TIMES.equals(limitType)) {
            return;
        }
        String dateKey = LocalDate.now().format(DATE_KEY_FORMATTER);
        String redisKey = CacheConstants.getScoreDailyLimitKey(userId, actionCode, dateKey);
        // 执行自增
        Long count = redisClient.incr(redisKey);
        // 仅首次写入时设置到次日零点过期
        if (count != null && count == 1L) {
            redisClient.expire(redisKey, secondsUntilTomorrow());
        }
    }

    /**
     * 在事务提交后异步写入积分流水
     *
     * @param scoreLog 积分流水实体
     */
    private void persistScoreLogAsyncAfterCommit(ScoreLogEntity scoreLog) {
        // 组装异步日志写入任务
        Runnable saveLogTask = () -> {
            // 调用DAO异步写入积分流水
            boolean scoreLogSaved = scoreLogDao.save(scoreLog);
            if (!scoreLogSaved) {
                log.error("异步写入积分流水失败: userId={}, actionCode={}, relationId={}",
                        scoreLog.getUserId(), scoreLog.getActionCode(), scoreLog.getRelationId());
            }
        };
        // 有事务上下文时在提交后触发异步任务，避免读到未提交数据
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                /**
                 * 在事务提交成功后执行异步写日志任务
                 */
                @Override
                public void afterCommit() {
                    // 调用异步助手执行日志落库
                    cacheAsyncHelper.saveLog(saveLogTask);
                }
            });
            return;
        }
        // 无事务上下文时直接异步执行
        cacheAsyncHelper.saveLog(saveLogTask);
    }

    /**
     * 计算到次日0点的剩余秒数
     *
     * @return 秒数
     */
    private long secondsUntilTomorrow() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrowStart = LocalDate.now().plusDays(1).atStartOfDay();
        long seconds = Duration.between(now, tomorrowStart).getSeconds();
        return Math.max(seconds, 1L);
    }
}

