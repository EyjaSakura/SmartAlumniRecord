package com.szu.alumni.application.community.service.post.impl;

import com.szu.alumni.application.community.service.post.PostUnlockService;
import com.szu.alumni.component.auth.service.score.ScoreRuntimeService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.template.RedissonLockTemplate;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.entity.post.PostUnlockEntity;
import com.szu.alumni.component.common.entity.score.ScoreRuleEntity;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.post.PostUnlockDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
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
 * 积分帖解锁：当场双边成交（解锁人 -N / 作者 +N），一帖一用户一次
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostUnlockServiceImpl implements PostUnlockService {

    private static final String POST_UNLOCK_ACTION_CODE = "post_unlock";
    private static final String POST_UNLOCK_INCOME_ACTION_CODE = "post_unlock_income";

    private final PostDao postDao;
    private final PostUnlockDao postUnlockDao;
    private final ScoreRuntimeService scoreRuntimeService;
    private final RedissonLockTemplate redissonLockTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean unlockPost(Long postId) {
        Long unlockerId = UserContextHolder.getUserId();
        AssertUtil.notNull(unlockerId, ResultCode.NO_LOGIN);
        AssertUtil.notNull(postId, ResultCode.BAD_REQUEST);

        PostEntity post = postDao.getById(postId);
        AssertUtil.notNull(post, ResultCode.POST_NOT_FOUND);
        AssertUtil.isTrue(PostStatusEnum.NORMAL.equals(post.getStatus()), ResultCode.POST_NOT_FOUND);

        Integer unlockScore = post.getUnlockScore() == null ? 0 : post.getUnlockScore();
        AssertUtil.isTrue(unlockScore > 0, ResultCode.POST_NOT_SCORE_POST);
        AssertUtil.isTrue(!unlockerId.equals(post.getUserId()), ResultCode.POST_CANNOT_UNLOCK_SELF);

        // 已解锁：幂等成功，不再扣分
        if (postUnlockDao.existsByPostIdAndUserId(postId, unlockerId)) {
            return true;
        }

        ScoreRuleEntity unlockRule = scoreRuntimeService.getEnabledRule(POST_UNLOCK_ACTION_CODE);
        AssertUtil.notNull(unlockRule, "未配置启用的积分帖解锁扣分规则");
        AssertUtil.isTrue(unlockRule.getScore() != null && unlockRule.getScore() < 0, "积分帖解锁扣分规则分值必须为负数");

        ScoreRuleEntity incomeRule = scoreRuntimeService.getEnabledRule(POST_UNLOCK_INCOME_ACTION_CODE);
        AssertUtil.notNull(incomeRule, "未配置启用的积分帖解锁收款规则");
        AssertUtil.isTrue(incomeRule.getScore() != null && incomeRule.getScore() > 0, "积分帖解锁收款规则分值必须为正数");

        Long authorId = post.getUserId();
        Long firstUserId = Math.min(unlockerId, authorId);
        Long secondUserId = Math.max(unlockerId, authorId);
        RLock firstLock = redissonLockTemplate.getLock(CacheConstants.getScoreUserLockKey(firstUserId));
        RLock secondLock = redissonLockTemplate.getLock(CacheConstants.getScoreUserLockKey(secondUserId));
        firstLock.lock();
        secondLock.lock();
        boolean unlockRegistered = registerUnlockAfterCompletion(firstLock, secondLock);
        try {
            if (postUnlockDao.existsByPostIdAndUserId(postId, unlockerId)) {
                return true;
            }
            scoreRuntimeService.checkDeductAvailableScore(unlockerId, -unlockScore);

            PostUnlockEntity unlockEntity = PostUnlockEntity.builder()
                    .postId(postId)
                    .userId(unlockerId)
                    .authorId(authorId)
                    .amount(unlockScore)
                    .build();
            try {
                AssertUtil.isTrue(postUnlockDao.save(unlockEntity), ResultCode.BUSINESS_ERROR);
            } catch (DuplicateKeyException ex) {
                // 并发下另一请求已写入：视为已解锁成功，不再二次扣分
                return true;
            }

            scoreRuntimeService.applyScoreChange(unlockerId, unlockRule, postId, "解锁积分帖", -unlockScore);
            scoreRuntimeService.applyScoreChange(authorId, incomeRule, postId, "积分帖被解锁收款", unlockScore);
            log.info("积分帖解锁成功: unlockerId={}, authorId={}, postId={}, amount={}",
                    unlockerId, authorId, postId, unlockScore);
            return true;
        } finally {
            if (!unlockRegistered) {
                redissonLockTemplate.unlock(secondLock);
                redissonLockTemplate.unlock(firstLock);
            }
        }
    }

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
