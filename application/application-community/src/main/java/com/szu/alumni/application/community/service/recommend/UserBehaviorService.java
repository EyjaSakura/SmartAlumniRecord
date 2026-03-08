package com.szu.alumni.application.community.service.recommend;

import com.szu.alumni.component.cache.template.CacheAsyncHelper;
import com.szu.alumni.component.common.entity.recommend.UserBehaviorEntity;
import com.szu.alumni.component.repository.dao.recommend.UserBehaviorDao;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 用户行为记录服务
 * 负责记录用户的所有行为轨迹，用于构建用户画像
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserBehaviorService {

    private final UserBehaviorDao userBehaviorDao;
    private final CacheAsyncHelper cacheAsyncHelper;

    /**
     * 记录用户行为（同步，默认目标类型为帖子）
     *
     * @param userId     用户ID
     * @param actionType 行为类型
     * @param targetId   目标ID（帖子ID等）
     * @return 是否成功
     */
    public boolean recordBehavior(Long userId, String actionType, Long targetId) {
        return recordBehavior(userId, actionType, targetId, UserBehaviorEntity.TargetType.POST);
    }

    /**
     * 记录用户行为（同步，带目标类型）
     *
     * @param userId     用户ID
     * @param actionType 行为类型
     * @param targetId   目标ID
     * @param targetType 目标类型
     * @return 是否成功
     */
    public boolean recordBehavior(Long userId, String actionType, Long targetId, String targetType) {
        // 使用AssertUtil进行参数校验，不满足时抛出业务异常
        AssertUtil.notNull(userId, "用户ID不能为空");
        AssertUtil.notNull(actionType, "行为类型不能为空");
        AssertUtil.notNull(targetId, "目标ID不能为空");

        try {
            // 调用UserBehaviorDao记录行为
            return userBehaviorDao.recordBehavior(userId, actionType, targetId, targetType);
        } catch (Exception e) {
            log.error("记录用户行为失败: userId={}, action={}, targetId={}",
                    userId, actionType, targetId, e);
            return false;
        }
    }

    /**
     * 记录用户行为（带扩展信息，同步）
     *
     * @param userId     用户ID
     * @param actionType 行为类型
     * @param targetId   目标ID
     * @param targetType 目标类型
     * @param extraInfo  扩展信息（如停留时长、来源页面等）
     * @return 是否成功
     */
    public boolean recordBehavior(Long userId, String actionType, Long targetId,
                                  String targetType, Map<String, Object> extraInfo) {
        AssertUtil.notNull(userId, "用户ID不能为空");
        AssertUtil.notNull(actionType, "行为类型不能为空");
        AssertUtil.notNull(targetId, "目标ID不能为空");

        try {
            UserBehaviorEntity behavior = UserBehaviorEntity.builder()
                    .userId(userId)
                    .actionType(actionType)
                    .targetId(targetId)
                    .targetType(targetType)
                    .extraInfo(extraInfo)
                    .build();

            return userBehaviorDao.save(behavior);

        } catch (Exception e) {
            log.error("记录用户行为失败: userId={}, action={}, targetId={}",
                    userId, actionType, targetId, e);
            return false;
        }
    }

    /**
     * 异步记录用户行为（通过CacheAsyncHelper提交，使用cacheAsyncExecutor线程池）
     * 适用于性能敏感场景，不阻塞主流程
     *
     * @param behavior 行为实体
     */
    public void recordBehaviorAsync(UserBehaviorEntity behavior) {
        if (behavior == null) {
            return;
        }
        // 使用CacheAsyncHelper提交异步任务，避免@Async自调用代理失效
        cacheAsyncHelper.execute(() -> {
            try {
                // 调用UserBehaviorDao保存行为
                userBehaviorDao.save(behavior);
                log.debug("异步记录用户行为成功: userId={}, action={}",
                        behavior.getUserId(), behavior.getActionType());
            } catch (Exception e) {
                log.error("异步记录用户行为失败: userId={}, action={}",
                        behavior.getUserId(), behavior.getActionType(), e);
            }
        });
    }

    /**
     * 异步记录用户行为（简化版，通过CacheAsyncHelper提交）
     *
     * @param userId     用户ID
     * @param actionType 行为类型
     * @param targetId   目标ID（默认帖子类型）
     */
    public void recordBehaviorAsync(Long userId, String actionType, Long targetId) {
        if (userId == null || actionType == null || targetId == null) {
            return;
        }
        // 构建行为实体后异步提交，避免主流程阻塞
        UserBehaviorEntity behavior = UserBehaviorEntity.of(userId, actionType, targetId);
        recordBehaviorAsync(behavior);
    }

    /**
     * 查询用户最近N天的行为记录
     *
     * @param userId 用户ID
     * @param days   天数
     * @return 行为记录列表
     */
    public List<UserBehaviorEntity> getUserRecentBehaviors(Long userId, int days) {
        if (userId == null || days <= 0) {
            return List.of();
        }

        try {
            // 调用UserBehaviorDao已有方法，避免在Service层构建Wrapper
            LocalDateTime startTime = LocalDateTime.now().minusDays(days);
            return userBehaviorDao.listRecentByUserId(userId, startTime);
        } catch (Exception e) {
            log.error("查询用户最近行为失败: userId={}, days={}", userId, days, e);
            return List.of();
        }
    }

    /**
     * 判断用户是否已与某个帖子互动过
     * 用于去重，避免重复推荐已互动内容
     *
     * @param userId 用户ID
     * @param postId 帖子ID
     * @return 是否已互动
     */
    public boolean hasUserInteracted(Long userId, Long postId) {
        if (userId == null || postId == null) {
            return false;
        }

        try {
            // 调用UserBehaviorDao已有方法，避免在Service层构建Wrapper
            return userBehaviorDao.existsByUserIdAndTarget(userId, postId, UserBehaviorEntity.TargetType.POST);
        } catch (Exception e) {
            log.error("判断用户是否互动失败: userId={}, postId={}", userId, postId, e);
            return false;
        }
    }

    /**
     * 获取用户最近N天已读的帖子ID列表
     * VIEW、LIKE、COMMENT 均视为已读，用于推荐去重
     *
     * @param userId 用户ID
     * @param days   最近N天
     * @return 帖子ID列表
     */
    public List<Long> getUserReadPostIds(Long userId, int days) {
        if (userId == null) {
            return List.of();
        }

        try {
            // 调用UserBehaviorDao已有方法，避免在Service层构建Wrapper
            return userBehaviorDao.listReadPostIds(userId, days);
        } catch (Exception e) {
            log.error("获取用户已读帖子失败: userId={}", userId, e);
            return List.of();
        }
    }

    /**
     * 批量记录用户行为
     *
     * @param behaviors 行为列表
     * @return 成功数量
     */
    public int batchRecordBehaviors(List<UserBehaviorEntity> behaviors) {
        if (behaviors == null || behaviors.isEmpty()) {
            return 0;
        }

        try {
            // 调用UserBehaviorDao批量保存
            boolean success = userBehaviorDao.saveBatch(behaviors);
            if (success) {
                log.info("批量记录用户行为成功: count={}", behaviors.size());
                return behaviors.size();
            }
            return 0;
        } catch (Exception e) {
            log.error("批量记录用户行为失败: count={}", behaviors.size(), e);
            return 0;
        }
    }

    /**
     * 统计用户某类型行为的数量
     *
     * @param userId     用户ID
     * @param actionType 行为类型
     * @param days       最近N天
     * @return 行为数量
     */
    public long countUserBehavior(Long userId, String actionType, int days) {
        if (userId == null || actionType == null) {
            return 0;
        }

        try {
            // 调用UserBehaviorDao已有方法，避免在Service层构建Wrapper
            LocalDateTime startTime = LocalDateTime.now().minusDays(days);
            return userBehaviorDao.countByUserIdAndActionType(userId, actionType, startTime);
        } catch (Exception e) {
            log.error("统计用户行为失败: userId={}, actionType={}", userId, actionType, e);
            return 0;
        }
    }
}
