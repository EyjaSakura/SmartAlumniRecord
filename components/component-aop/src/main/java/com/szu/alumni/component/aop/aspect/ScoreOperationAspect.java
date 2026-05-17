package com.szu.alumni.component.aop.aspect;

import com.szu.alumni.component.aop.annotation.ScoreOperation;
import com.szu.alumni.component.auth.service.score.ScoreRuntimeService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.template.RedissonLockTemplate;
import com.szu.alumni.component.common.dto.score.request.ScoreOperationParam;
import com.szu.alumni.component.common.entity.score.ScoreRuleEntity;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.redisson.api.RLock;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 积分操作切面
 * 顺序设置在权限切面后面，用于统一处理积分限次、减分校验和积分落账。
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Aspect
@Component
@Order(110)
@RequiredArgsConstructor
public class ScoreOperationAspect {

    private final ScoreRuntimeService scoreRuntimeService;
    private final RedissonLockTemplate redissonLockTemplate;

    /**
     * 环绕处理积分操作
     *
     * @param joinPoint 切入点
     * @param scoreOperation 积分注解
     * @return 原方法执行结果
     * @throws Throwable 原方法异常
     */
    @Around("@annotation(scoreOperation)")
    public Object handleScoreOperation(ProceedingJoinPoint joinPoint, ScoreOperation scoreOperation) throws Throwable {
        // 解析积分归属用户ID（优先参数指定，其次当前登录用户）
        Long scoreUserId = resolveScoreUserId(joinPoint);
        // 确保积分归属用户存在
        AssertUtil.notNull(scoreUserId, ResultCode.NO_LOGIN);
        // 直接使用注解值作为 actionCode，管理端按该值配置规则
        String actionCode = scoreOperation.value();
        // 查询启用状态积分规则
        ScoreRuleEntity scoreRule = scoreRuntimeService.getEnabledRule(actionCode);
        if (scoreRule == null) {
            log.warn("未找到启用积分规则，跳过积分处理: scene={}, actionCode={}", scoreOperation.value(), actionCode);
            // 调用原业务方法继续执行
            return joinPoint.proceed();
        }

        // 以用户维度加锁，确保预检查与积分落账串行执行
        String lockKey = CacheConstants.getScoreUserLockKey(scoreUserId);
        // 通过模板获取分布式锁对象
        RLock lock = redissonLockTemplate.getLock(lockKey);
        // 获取分布式锁（Watchdog自动续期，适配业务执行时间不确定场景）
        lock.lock();
        try {
            return doWithScoreRule(joinPoint, scoreOperation, scoreUserId, scoreRule);
        } finally {
            // 当前线程持有锁时才执行释放，防止误删他人锁
            redissonLockTemplate.unlock(lock);
        }
    }

    /**
     * 在用户锁内执行积分逻辑
     *
     * @param joinPoint 切入点
     * @param scoreOperation 积分注解
     * @param scoreUserId 积分归属用户ID
     * @param scoreRule 积分规则
     * @return 原方法执行结果
     * @throws Throwable 原方法异常
     */
    private Object doWithScoreRule(ProceedingJoinPoint joinPoint, ScoreOperation scoreOperation, Long scoreUserId, ScoreRuleEntity scoreRule) throws Throwable {
        // 锁内预检查限次
        boolean limitExceeded = scoreRuntimeService.isLimitExceeded(
                scoreUserId,
                scoreRule.getActionCode(),
                scoreRule.getLimitType(),
                scoreRule.getDailyMaxTimes()
        );

        // 加分场景超限：不加分，但业务继续执行
        if (scoreRule.getScore() > 0 && limitExceeded) {
            log.info("加分次数已用完，跳过加分并继续业务: userId={}, actionCode={}", scoreUserId, scoreRule.getActionCode());
            // 调用原业务方法继续执行
            return joinPoint.proceed();
        }

        // 减分场景超限：直接拦截
        AssertUtil.isTrue(!(scoreRule.getScore() < 0 && limitExceeded), "减分次数已达上限，无法继续减分");
        // 减分场景余额预检查
        if (scoreRule.getScore() < 0) {
            // 调用运行时服务校验余额是否充足
            scoreRuntimeService.checkDeductAvailableScore(scoreUserId, scoreRule.getScore());
        }

        // 先执行业务逻辑，业务成功后再落积分
        Object result = joinPoint.proceed();

        // 解析关联业务ID
        Long relationId = resolveRelationId(joinPoint);
        // 解析流水备注
        String remark = resolveRemark(joinPoint, scoreOperation, scoreRule);
        // 调用运行时服务执行积分变更
        scoreRuntimeService.applyScoreChange(scoreUserId, scoreRule, relationId, remark);
        return result;
    }

    /**
     * 解析积分归属用户ID
     *
     * @param joinPoint 切入点
     * @return 用户ID
     */
    private Long resolveScoreUserId(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args != null) {
            for (Object arg : args) {
                if (arg instanceof ScoreOperationParam scoreOperationParam && scoreOperationParam.getScoreUserId() != null) {
                    return scoreOperationParam.getScoreUserId();
                }
            }
        }
        return UserContextHolder.getUserId();
    }

    /**
     * 解析关联业务ID
     *
     * @param joinPoint 切入点
     * @return 关联业务ID
     */
    private Long resolveRelationId(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args != null) {
            for (Object arg : args) {
                if (arg instanceof ScoreOperationParam scoreOperationParam) {
                    return scoreOperationParam.getScoreRelationId();
                }
            }
        }
        return 0L;
    }

    /**
     * 解析流水备注
     *
     * @param joinPoint 切入点
     * @param scoreOperation 积分注解
     * @param scoreRule 积分规则
     * @return 流水备注
     */
    private String resolveRemark(ProceedingJoinPoint joinPoint, ScoreOperation scoreOperation, ScoreRuleEntity scoreRule) {
        Object[] args = joinPoint.getArgs();
        if (args != null) {
            for (Object arg : args) {
                if (arg instanceof ScoreOperationParam scoreOperationParam && scoreOperationParam.getScoreRemark() != null) {
                    return scoreOperationParam.getScoreRemark();
                }
            }
        }
        return "积分场景[" + scoreOperation.value() + "]触发积分变更，actionCode=" + scoreRule.getActionCode();
    }
}

