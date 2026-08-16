package com.szu.alumni.application.community.service.post.impl;

import com.szu.alumni.application.community.service.post.PostTipService;
import com.szu.alumni.component.auth.service.score.ScoreRuntimeService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.template.RedissonLockTemplate;
import com.szu.alumni.component.common.dto.post.request.PostTipRequest;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.entity.post.PostTipEntity;
import com.szu.alumni.component.common.entity.score.ScoreRuleEntity;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.post.PostTipDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 帖子打赏：当场双边成交（打赏人 -N / 作者 +N），一帖一用户一次
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostTipServiceImpl implements PostTipService {

    private static final String POST_TIP_ACTION_CODE = "post_tip";
    private static final String POST_TIP_INCOME_ACTION_CODE = "post_tip_income";

    private final PostDao postDao;
    private final PostTipDao postTipDao;
    private final ScoreRuntimeService scoreRuntimeService;
    private final RedissonLockTemplate redissonLockTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean tipPost(Long postId, PostTipRequest request) {
        Long tipperId = UserContextHolder.getUserId();
        AssertUtil.notNull(tipperId, ResultCode.NO_LOGIN);
        AssertUtil.notNull(postId, ResultCode.BAD_REQUEST);
        AssertUtil.notNull(request.getAmount(), ResultCode.POST_TIP_AMOUNT_INVALID);
        AssertUtil.isTrue(request.getAmount() > 0, ResultCode.POST_TIP_AMOUNT_INVALID);

        PostEntity post = postDao.getById(postId);
        AssertUtil.notNull(post, ResultCode.POST_NOT_FOUND);
        AssertUtil.isTrue(PostStatusEnum.NORMAL.equals(post.getStatus()), ResultCode.POST_NOT_FOUND);
        AssertUtil.isTrue(!tipperId.equals(post.getUserId()), ResultCode.POST_CANNOT_TIP_SELF);
        AssertUtil.isTrue(!postTipDao.existsByPostIdAndUserId(postId, tipperId), ResultCode.POST_ALREADY_TIPPED);

        ScoreRuleEntity tipRule = scoreRuntimeService.getEnabledRule(POST_TIP_ACTION_CODE);
        AssertUtil.notNull(tipRule, "未配置启用的打赏扣分规则");
        AssertUtil.isTrue(tipRule.getScore() != null && tipRule.getScore() < 0, "打赏扣分规则分值必须为负数");

        ScoreRuleEntity incomeRule = scoreRuntimeService.getEnabledRule(POST_TIP_INCOME_ACTION_CODE);
        AssertUtil.notNull(incomeRule, "未配置启用的打赏收款规则");
        AssertUtil.isTrue(incomeRule.getScore() != null && incomeRule.getScore() > 0, "打赏收款规则分值必须为正数");

        Integer amount = request.getAmount();
        Long authorId = post.getUserId();

        Long firstUserId = Math.min(tipperId, authorId);
        Long secondUserId = Math.max(tipperId, authorId);
        RLock firstLock = redissonLockTemplate.getLock(CacheConstants.getScoreUserLockKey(firstUserId));
        RLock secondLock = redissonLockTemplate.getLock(CacheConstants.getScoreUserLockKey(secondUserId));
        firstLock.lock();
        secondLock.lock();
        boolean unlockRegistered = registerUnlockAfterCompletion(firstLock, secondLock);
        try {
            AssertUtil.isTrue(!postTipDao.existsByPostIdAndUserId(postId, tipperId), ResultCode.POST_ALREADY_TIPPED);
            scoreRuntimeService.checkDeductAvailableScore(tipperId, -amount);

            PostTipEntity tipEntity = PostTipEntity.builder()
                    .postId(postId)
                    .userId(tipperId)
                    .authorId(authorId)
                    .amount(amount)
                    .build();
            try {
                AssertUtil.isTrue(postTipDao.save(tipEntity), ResultCode.BUSINESS_ERROR);
            } catch (DuplicateKeyException ex) {
                throw new BusinessException(ResultCode.POST_ALREADY_TIPPED);
            }

            scoreRuntimeService.applyScoreChange(tipperId, tipRule, postId, "打赏帖子", -amount);
            scoreRuntimeService.applyScoreChange(authorId, incomeRule, postId, "收到帖子打赏", amount);
            log.info("帖子打赏成功: tipperId={}, authorId={}, postId={}, amount={}", tipperId, authorId, postId, amount);
            return true;
        } finally {
            // 无事务同步时，方法结束即释放锁；有事务时在 afterCompletion 释放
            if (!unlockRegistered) {
                redissonLockTemplate.unlock(secondLock);
                redissonLockTemplate.unlock(firstLock);
            }
        }
    }

    /**
     * @return true 已注册事务结束后解锁；false 无事务同步，调用方需自行解锁
     */
    private boolean registerUnlockAfterCompletion(RLock firstLock, RLock secondLock) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return false;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                redissonLockTemplate.unlock(secondLock);
                redissonLockTemplate.unlock(firstLock);
            }
        });
        return true;
    }
}
