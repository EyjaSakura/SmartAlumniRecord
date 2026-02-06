package com.szu.alumni.application.community.controller.recommend;

import com.szu.alumni.application.community.service.recommend.RecommendationService;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.post.response.PostResponse;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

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

    /**
     * 获取推荐帖子列表
     * 基于用户画像的个性化推荐
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 推荐帖子列表
     */
    @GetMapping("/posts")
    @Operation(
        summary = "获取推荐帖子", 
        description = "基于用户兴趣、好友动态、热门内容等多维度推荐帖子"
    )
    public Result<PageResult<PostResponse>> getRecommendedPosts(
        @Parameter(description = "页码，从1开始", example = "1")
        @RequestParam(defaultValue = "1") Integer pageNum,
        
        @Parameter(description = "每页大小", example = "20")
        @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        // 记录请求日志
        Long userId = UserContextHolder.getUserId();
        log.info("获取推荐帖子: userId={}, pageNum={}, pageSize={}", userId, pageNum, pageSize);

        // 参数校验
        if (pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize < 1 || pageSize > 100) {
            pageSize = 20;
        }

        // 调用推荐服务
        PageResult<PostResponse> result = recommendationService.recommendPosts(pageNum, pageSize);

        return Result.success(result);
    }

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
}

