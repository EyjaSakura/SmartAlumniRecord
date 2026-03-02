package com.szu.alumni.application.community.controller.recommend;

import com.szu.alumni.application.community.schedule.RecommendScheduleTask;
import com.szu.alumni.application.community.service.recommend.RecommendationService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.cache.template.CacheAsyncHelper;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 推荐控制器
 * 提供个性化推荐接口
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/community/recommend")
@RequiredArgsConstructor
@Tag(name = "推荐系统", description = "个性化推荐相关接口")
@RequirePermission("post")
public class RecommendController {

    private final RecommendationService recommendationService;
    // 定时任务，用于手动触发向量生成（开发/测试阶段使用，生产可通过定时任务自动执行）
    private final RecommendScheduleTask recommendScheduleTask;
    private final CacheAsyncHelper cacheAsyncHelper;

    /**
     * 刷新用户画像
     * 手动触发用户画像重建，清除推荐缓存
     *
     * @return 操作结果
     */
    @PostMapping("/profile/refresh")
    @Operation(
            summary = "刷新用户画像",
            description = "手动触发用户画像重新计算，用于用户兴趣发生变化后更新推荐"
    )
    public Result<Void> refreshUserProfile() {
        Long userId = UserContextHolder.getUserId();
        log.info("刷新用户画像请求: userId={}", userId);

        if (userId == null) {
            return Result.fail("用户未登录");
        }

        // 异步刷新画像
        recommendationService.refreshUserProfileAsync(userId);

        return Result.success();
    }

    /**
     * 清除推荐缓存
     * 用于调试或用户主动刷新推荐
     *
     * @return 操作结果
     */
    @DeleteMapping("/cache")
    @Operation(
            summary = "清除推荐缓存",
            description = "清除当前用户的推荐缓存，下次请求将重新计算推荐"
    )
    public Result<Void> clearRecommendCache() {
        Long userId = UserContextHolder.getUserId();
        log.info("清除推荐缓存请求: userId={}", userId);

        if (userId == null) {
            return Result.fail("用户未登录");
        }

        recommendationService.clearRecommendCache(userId);

        return Result.success();
    }

    /**
     * 手动触发帖子向量生成（开发/测试接口）
     * 正常情况下向量生成由凌晨2点定时任务完成，此接口用于立即触发以便测试向量召回效果
     * 生成完成后需调用 /profile/refresh 和 DELETE /cache 才能看到最新推荐结果
     *
     * @return 操作结果
     */
    @PostMapping("/admin/vectors/generate")
    @Operation(
            summary = "手动触发帖子向量生成",
            description = "异步生成最近30天帖子的512维特征向量，生成后向量召回才能生效。" +
                    "完成后请依次调用：刷新画像 → 清除缓存 → 重新获取推荐"
    )
    public Result<Void> triggerPostVectorGeneration() {
        log.info("手动触发帖子向量生成");
        // 异步执行，避免阻塞请求
        cacheAsyncHelper.execute(recommendScheduleTask::updatePostVectors);
        return Result.success();
    }
}

