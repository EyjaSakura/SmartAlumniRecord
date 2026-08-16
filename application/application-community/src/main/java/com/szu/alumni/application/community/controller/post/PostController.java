package com.szu.alumni.application.community.controller.post;

import com.szu.alumni.application.community.service.post.PostService;
import com.szu.alumni.application.community.service.post.PostTipService;
import com.szu.alumni.application.community.service.post.PostUnlockService;
import com.szu.alumni.component.aop.annotation.ScoreOperation;
import com.szu.alumni.component.aop.annotation.RequirePermission;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.post.request.PostPublishAdminRequest;
import com.szu.alumni.component.common.dto.post.request.PostPublishRequest;
import com.szu.alumni.component.common.dto.post.request.PostQueryRequest;
import com.szu.alumni.component.common.dto.post.request.PostTipRequest;
import com.szu.alumni.component.common.dto.post.response.PostDetailResponse;
import com.szu.alumni.component.common.dto.post.response.PostResponse;
import com.szu.alumni.component.common.dto.post.common.TemplateConfigInfo;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 帖子控制器
 * 提供帖子的增删改查、点赞、评论等接口
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/community/posts")
@RequiredArgsConstructor
@Tag(name = "帖子管理", description = "帖子相关接口")
@RequirePermission("post")
public class PostController {

    private final PostService postService;
    private final PostTipService postTipService;
    private final PostUnlockService postUnlockService;

    /**
     * 获取帖子模板详情（用于前端发帖）
     * 
     * @param templateCode 模板编码
     * @return 模板配置详情（简化版）
     */
    @GetMapping("/templates/{templateCode}")
    @Operation(summary = "获取帖子模板详情", description = "获取模板详情，用于前端发帖时展示扩展字段")
    public Result<TemplateConfigInfo> getPostTemplate(
            @Parameter(description = "模板编码", required = true)
            @PathVariable String templateCode) {
        // 记录日志
        log.debug("查询帖子模板详情：templateCode={}", templateCode);

        TemplateConfigInfo simpleResponse = postService.getTemplateDetail(templateCode);

        // 返回成功响应
        return Result.success(simpleResponse);
    }

    /**
     * 发布帖子
     * 
     * @param request 发布帖子请求
     * @return 帖子ID
     */
    @PostMapping
    @RequirePermission("post:create")
    @ScoreOperation("post_publish")
    @Operation(summary = "发布帖子", description = "发布新帖子，支持图文混排")
    public Result<Long> publishPost(@Valid @RequestBody PostPublishRequest request) {
        // 记录日志
        log.info("发布帖子请求：title={}", request.getTitle());
        
        // 调用服务发布帖子
        Long postId = postService.publishPost(request);
        
        // 返回成功响应
        return Result.success("发布成功", postId);
    }

    /**
     *
     * 管理员选择 特定用户 发布帖子
     *
     * @param request 发布帖子请求
     * @return 帖子ID
     */
    @PostMapping("/admin")
    @RequirePermission("post:admin:create")
    @Operation(summary = "管理员选择特定用户发布帖子", description = "管理员选择特定用户发布帖子，支持图文混排")
    public Result<Long> publishPostAdmin(@Valid @RequestBody PostPublishAdminRequest request) {

        log.info("管理员选择特定用户发布帖子请求：userId = {},title={}", request.getUserId(),request.getTitle());

        // 调用服务发布帖子
        Long postId = postService.publishPostAdmin(request);

        // 返回成功响应
        return Result.success("发布成功", postId);
    }

    /**
     * 分页查询帖子列表
     * 
     * @param request 查询条件
     * @return 帖子列表（分页）
     */
    @PostMapping("/page")
    @Operation(summary = "分页查询帖子列表", description = "分页查询帖子列表，支持多种筛选和排序")
    public Result<PageResult<PostResponse>> getPostList(@Valid @RequestBody PostQueryRequest request) {
        // 记录日志
        log.debug("查询帖子列表：pageNum={}, pageSize={}, sortBy={}", 
                request.getPageNum(), request.getPageSize(), request.getSortBy());
        List<PostStatusEnum> postStatusEnumList = List.of(PostStatusEnum.NORMAL);
        // 调用服务查询帖子列表
        PageResult<PostResponse> result = postService.getPostList(request, postStatusEnumList);
        
        // 返回成功响应
        return Result.success(result);
    }

    /**
     * 查询帖子详情
     * 
     * @param postId 帖子ID
     * @return 帖子详情
     */
    @GetMapping("/{postId}")
    @Operation(summary = "查询帖子详情", description = "根据ID查询帖子完整信息")
    public Result<PostDetailResponse> getPostDetail(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId) {
        // 记录日志
        log.debug("查询帖子详情：postId={}", postId);
        
        // 调用服务查询帖子详情
        List<PostStatusEnum> postStatusEnumList = List.of(PostStatusEnum.NORMAL);
        PostDetailResponse detail = postService.getPostDetail(postId, postStatusEnumList);
        
        // 返回成功响应
        return Result.success(detail);
    }

    /**
     * 编辑帖子
     * 
     * @param postId 帖子ID
     * @param request 更新内容
     * @return 操作结果
     */
    @PutMapping("/{postId}")
    @RequirePermission("post:update")
    @Operation(summary = "编辑帖子", description = "编辑帖子内容，仅作者可操作")
    public Result<Void> updatePost(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId,
            @Valid @RequestBody PostPublishRequest request) {
        // 记录日志
        log.info("编辑帖子：postId={}", postId);
        
        // 调用服务更新帖子
        postService.updatePost(postId, request);
        
        // 返回成功响应
        return Result.success();
    }

    /**
     * 删除帖子（软删除，将状态置为已删除）
     * 
     * @param postId 帖子ID
     * @return 操作结果
     */
    @DeleteMapping("/{postId}")
    @RequirePermission("post:delete")
    @Operation(summary = "删除帖子", description = "删除帖子（将状态置为已删除），仅作者可操作")
    public Result<Void> deletePost(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId) {
        // 记录日志
        log.info("删除帖子：postId={}", postId);
        
        // 调用服务删除帖子（软删除，状态改为 DELETED）
        postService.deletePost(postId);
        
        // 返回成功响应
        return Result.success();
    }

    /**
     * 置顶帖子
     * 
     * @param postId 帖子ID
     * @return 操作结果
     */
    @PutMapping("/{postId}/top")
    @RequirePermission("post:top")
    @Operation(summary = "置顶帖子", description = "置顶帖子，需要班级档长权限")
    public Result<Void> topPost(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId) {
        // 记录日志
        log.info("置顶帖子：postId={}", postId);
        
        // 调用服务置顶帖子
        postService.topPost(postId);
        
        // 返回成功响应
        return Result.success();
    }

    /**
     * 取消置顶
     * 
     * @param postId 帖子ID
     * @return 操作结果
     */
    @PutMapping("/{postId}/untop")
    @RequirePermission("post:untop")
    @Operation(summary = "取消置顶", description = "取消帖子置顶")
    public Result<Void> untopPost(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId) {
        // 记录日志
        log.info("取消置顶：postId={}", postId);
        
        // 调用服务取消置顶
        postService.untopPost(postId);
        
        // 返回成功响应
        return Result.success();
    }

    /**
     * 打赏帖子（动态金额；同一用户对同一帖只能打赏一次）
     *
     * @param postId  帖子ID
     * @param request 打赏金额
     * @return 操作结果
     */
    @PostMapping("/{postId}/tip")
    @Operation(summary = "打赏帖子", description = "对帖子打赏指定积分，打赏人扣分、作者加分；同一用户对同一帖只能打赏一次")
    public Result<Boolean> tipPost(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId,
            @Valid @RequestBody PostTipRequest request) {
        log.info("打赏帖子：postId={}, amount={}", postId, request.getAmount());
        return Result.success(postTipService.tipPost(postId, request));
    }

    /**
     * 解锁积分帖（金额取帖子定价；同一用户对同一帖只扣一次）
     */
    @PostMapping("/{postId}/unlock")
    @Operation(summary = "解锁积分帖", description = "支付帖子定价积分解锁正文；同一用户对同一帖只扣一次")
    public Result<Boolean> unlockPost(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId) {
        log.info("解锁积分帖：postId={}", postId);
        return Result.success(postUnlockService.unlockPost(postId));
    }

    /**
     * 点赞帖子
     * 
     * @param postId 帖子ID
     * @return 操作结果
     */
    @PostMapping("/{postId}/like")
    @RequirePermission("post:like")
    @ScoreOperation("post_like")
    @Operation(summary = "点赞帖子", description = "对帖子进行点赞")
    public Result<Void> likePost(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId) {
        // 记录日志
        log.debug("点赞帖子：postId={}", postId);
        
        // 调用服务点赞帖子
        postService.likePost(postId);
        
        // 返回成功响应
        return Result.success();
    }

    /**
     * 取消点赞
     * 
     * @param postId 帖子ID
     * @return 操作结果
     */
    @DeleteMapping("/{postId}/like")
    @RequirePermission("post:unlike")
    @Operation(summary = "取消点赞", description = "取消帖子点赞")
    public Result<Void> unlikePost(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId) {
        // 记录日志
        log.debug("取消点赞：postId={}", postId);
        
        // 调用服务取消点赞
        postService.unlikePost(postId);
        
        // 返回成功响应
        return Result.success();
    }

    /**
     * 我的点赞列表
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 点赞的帖子列表
     */
    @GetMapping("/liked")
    @Operation(summary = "我的点赞列表", description = "查询当前用户点赞过的帖子列表")
    public Result<PageResult<PostResponse>> getMyLikedPosts(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize) {
        // 记录日志
        log.debug("查询我的点赞列表：pageNum={}, pageSize={}", pageNum, pageSize);
        
        // 调用服务查询点赞列表
        PageResult<PostResponse> result = postService.getMyLikedPosts(pageNum, pageSize);
        
        // 返回成功响应
        return Result.success(result);
    }

    /**
     * 我发布的帖子列表
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 我发布的帖子列表
     */
    @GetMapping("/published")
    @Operation(summary = "我发布的帖子列表", description = "查询当前用户发布的帖子列表")
    public Result<PageResult<PostResponse>> getMyPublishedPosts(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize) {
        // 记录日志
        log.debug("查询我发布的帖子列表：pageNum={}, pageSize={}", pageNum, pageSize);
        
        // 调用服务查询发布列表
        PageResult<PostResponse> result = postService.getMyPublishedPosts(pageNum, pageSize);
        
        // 返回成功响应
        return Result.success(result);
    }

    /**
     * 分享帖子
     * 
     * @param postId 帖子ID
     * @return 操作结果
     */
    @PostMapping("/{postId}/share")
    @RequirePermission("post:share")
    @ScoreOperation("post_share")
    @Operation(summary = "分享帖子", description = "记录帖子分享行为")
    public Result<Void> sharePost(
            @Parameter(description = "帖子ID", required = true)
            @PathVariable Long postId) {
        // 记录日志
        log.debug("分享帖子：postId={}", postId);
        
        // 调用服务记录分享
        postService.sharePost(postId);
        
        // 返回成功响应
        return Result.success();
    }

    /**
     * 获取推荐帖子列表
     * 基于用户画像的个性化推荐
     *
     * @param pageNum  页码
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

        pageNum = pageNum <= 0 ? 1 : pageNum;
        pageSize = pageSize <= 0 || pageSize > 100 ? 20 : pageSize;

        // 调用推荐服务
        PageResult<PostResponse> result = postService.recommendPosts(pageNum, pageSize);

        return Result.success(result);
    }


    /**
     * 机器人批量发帖接口
     * 查询所有已认证用户，按发帖量少的用户优先分配帖子进行发布
     *
     * @param requests 帖子内容列表
     * @return 成功发布的帖子ID列表
     */
    @PostMapping("/robot/batch")
    @RequirePermission("post:robot:batch")
    @Operation(summary = "机器人批量发帖", description = "按已认证用户发帖量最少优先策略，批量以用户身份发布帖子")
    public Result<List<Long>> robotBatchPublishPosts(@Valid @RequestBody List<PostPublishRequest> requests) {
        // 记录日志
        log.info("机器人批量发帖请求：共 {} 条帖子", requests.size());

        // 调用服务层执行批量发帖逻辑
        List<Long> postIds = postService.robotBatchPublishPosts(requests);

        // 返回成功响应
        return Result.success("批量发帖成功", postIds);
    }

    /**
     * 布隆过滤器异常失效补偿预留接口
     */
//    private final RBloomFilter<Long> postDetailCachePenetrationBloomFilter;
//    @GetMapping("/1")
//    public Result<Void> test() {
//        // 添加布隆过滤器
//        boolean add = postDetailCachePenetrationBloomFilter.add(60L);
//        AssertUtil.isTrue(add, ResultCode.POST_SAVE_ERROR);
//        return Result.success();
//    }

}

