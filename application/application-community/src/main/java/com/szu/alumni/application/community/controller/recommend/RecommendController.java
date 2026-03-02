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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 推荐系统控制器
 * 提供用户画像刷新和推荐系统初始化接口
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
    private final RecommendScheduleTask recommendScheduleTask;
    private final CacheAsyncHelper cacheAsyncHelper;

    /**
     * 刷新当前用户的画像与推荐缓存
     * 触发后会异步完成：重建兴趣向量、标签偏好，并清除旧推荐缓存
     * 下次调用推荐接口时即可获得基于最新行为的推荐结果
     * 注：clearRecommendCache 已合并到此接口内部，不再单独暴露
     *
     * @return 操作结果
     */
    @PostMapping("/profile/refresh")
    @Operation(
            summary = "刷新用户画像",
            description = "重新计算当前用户的兴趣向量和标签偏好，并清除推荐缓存。" +
                    "每次点赞/评论/浏览等行为后调用即可获得最新推荐。"
    )
    public Result<Void> refreshUserProfile() {
        Long userId = UserContextHolder.getUserId();
        log.info("刷新用户画像请求: userId={}", userId);

        if (userId == null) {
            return Result.fail("用户未登录");
        }

        // 异步刷新画像（内部包含：清除画像缓存 → 重建画像 → 清除推荐缓存）
        recommendationService.refreshUserProfileAsync(userId);

        return Result.success("画像刷新任务已提交，稍后重新获取推荐即可", null);
    }

    /**
     * 一键初始化推荐系统（管理接口）
     * 按顺序异步执行全部定时任务，适用于：
     *   - 系统首次上线，历史帖子没有向量
     *   - 大批量导入测试数据后需要立即生效
     *   - 手动触发全量数据同步
     *
     * 执行顺序（串行，保证依赖关系）：
     *   1. 更新热门帖子缓存（供热门召回使用）
     *   2. 生成所有帖子向量（DashScope Embedding，供向量召回使用）
     *   3. 重建所有活跃用户画像（依赖帖子向量）
     *   4. 预热活跃用户的推荐缓存（依赖用户画像）
     *
     * 注意：DashScope API 调用有费用，数据量大时谨慎使用
     *
     * @return 操作结果（任务已异步启动）
     */
    @PostMapping("/admin/init")
    @Operation(
            summary = "一键初始化推荐系统",
            description = "异步串行执行：更新热门缓存 → 生成帖子向量 → 重建用户画像 → 预热推荐缓存。" +
                    "任务在后台运行，可通过日志观察进度。完成后直接调用推荐接口即可获得结果。"
    )
    public Result<Void> initRecommendSystem() {
        log.info("一键初始化推荐系统请求");

        // 串行执行保证依赖顺序：帖子向量 → 用户画像 → 推荐缓存
        cacheAsyncHelper.execute(() -> {
            log.info("======= 推荐系统一键初始化开始 =======");
            long total = System.currentTimeMillis();

            // 第1步：更新热门帖子缓存（供热门召回使用，与其他步骤无依赖）
            recommendScheduleTask.updateHotPostsCache();

            // 第2步：生成帖子向量（调用DashScope Embedding，耗时较长）
            recommendScheduleTask.updatePostVectors();

            // 第3步：重建活跃用户画像（依赖第2步的帖子向量）
            recommendScheduleTask.updateUserProfiles();

            // 第4步：预热推荐缓存（依赖第3步的用户画像）
            recommendScheduleTask.warmupRecommendCache();

            log.info("======= 推荐系统一键初始化完成，总耗时={}ms =======",
                    System.currentTimeMillis() - total);
        });

        return Result.success("推荐系统初始化任务已异步启动，请通过日志观察进度", null);
    }
}
