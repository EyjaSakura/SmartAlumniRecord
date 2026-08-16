package com.szu.alumni.application.community.service.post.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.szu.alumni.application.community.service.post.PostModerationService;
import com.szu.alumni.application.community.service.post.PostService;
import com.szu.alumni.application.community.service.recommend.RecommendationService;
import com.szu.alumni.application.community.service.recommend.UserBehaviorService;
import com.szu.alumni.component.common.constant.UserTypeConstant;
import com.szu.alumni.component.common.dto.post.request.PostPublishAdminRequest;
import com.szu.alumni.component.common.entity.recommend.UserBehaviorEntity;
import com.szu.alumni.application.community.statemachine.PostStateMachineHandler;
import com.szu.alumni.application.community.strategy.post.PostExecutorContext;
import com.szu.alumni.component.aop.annotation.CacheDoubleDelete;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.post.common.TemplateConfigInfo;
import com.szu.alumni.component.common.dto.post.common.TemplateFieldInfo;
import com.szu.alumni.component.common.dto.post.request.PostPublishRequest;
import com.szu.alumni.component.common.dto.post.request.PostQueryRequest;
import com.szu.alumni.component.common.dto.post.response.PostDetailResponse;
import com.szu.alumni.component.common.dto.post.response.PostResponse;
import com.szu.alumni.component.common.dto.post.response.TemplateConfigResponse;
import com.szu.alumni.component.common.entity.post.ContentBlock;
import com.szu.alumni.component.common.entity.post.PostEntity;
import com.szu.alumni.component.common.entity.role.RoleEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.enums.ContentBlockTypeEnum;
import com.szu.alumni.component.common.enums.PostEventEnum;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.common.enums.RoleEnum;
import com.szu.alumni.component.common.utils.FindUtils;
import com.szu.alumni.component.feign.client.manager.PostTemplateClient;
import com.szu.alumni.component.repository.dao.post.PostDao;
import com.szu.alumni.component.repository.dao.post.PostLikeDao;
import com.szu.alumni.component.repository.dao.post.PostUnlockDao;
import com.szu.alumni.component.repository.dao.relation.UserAlumniDao;
import com.szu.alumni.component.repository.dao.relation.UserRoleDao;
import com.szu.alumni.component.repository.dao.role.RoleDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.component.common.entity.relation.UserAlumniEntity;
import com.szu.alumni.framework.auth.context.UserContext;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.response.Result;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 帖子服务实现类
 * 提供帖子的增删改查、点赞、评论等功能
 * 包含缓存优化和性能优化
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostDao postDao;
    private final UserDao userDao;
    private final PostLikeDao postLikeDao;
    private final PostUnlockDao postUnlockDao;
    private final UserRoleDao userRoleDao;
    private final RoleDao roleDao;
    private final RedisClient redisClient;
    private final PostTemplateClient postTemplateClient;
    private final PostExecutorContext postExecutorContext;
    private final RecommendationService recommendationService;
    // 行为埋点服务：记录用户与帖子的交互行为，用于推荐算法构建用户画像
    private final UserBehaviorService userBehaviorService;
    private final PostModerationService postModerationService;
    private final PostStateMachineHandler postStateMachineHandler;
    private final RBloomFilter<Long> postDetailCachePenetrationBloomFilter;
    // 认证用户关联DAO：用于查询所有已完成认证的用户（tb_user_alumni）
    private final UserAlumniDao userAlumniDao;
    @Lazy
    @Autowired
    private PostServiceImpl postService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publishPost(PostPublishRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 校验请求参数
        validateRequest(request);

        // 记录日志
        log.info("用户 {} 发布帖子：title={}", userId, request.getTitle());

        // 构建帖子实体，状态设置为 REVIEWING（审核中）
        PostEntity postEntity = buildPostEntity(request, userId);
        postEntity.setStatus(PostStatusEnum.REVIEWING);

        log.info("publishPost - 保存前的postType: {}", postEntity.getPostType());

        // 保存到数据库
        boolean saved = postDao.save(postEntity);

        log.info("publishPost - 保存后的postType: {}", postEntity.getPostType());
        AssertUtil.isTrue(saved, ResultCode.POST_SAVE_ERROR);

        // 添加布隆过滤器
        boolean add = postDetailCachePenetrationBloomFilter.add(postEntity.getId());
        AssertUtil.isTrue(add, ResultCode.POST_SAVE_ERROR);

        // 记录成功日志
        log.info("帖子发布成功：postId={}，进入审核状态", postEntity.getId());

        // 异步埋点：记录用户发布行为，用于推荐算法更新用户画像
        userBehaviorService.recordBehaviorAsync(userId, UserBehaviorEntity.ActionType.PUBLISH, postEntity.getId());

        // 触发异步审核（使用状态机）
        postModerationService.moderatePostAsync(postEntity);

        return postEntity.getId();
    }

    /**
     * 管理员发布帖子
     *
     * @param request 帖子请求
     * @return 帖子ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publishPostAdmin(PostPublishAdminRequest request) {

        // 验证当前特定发帖用户
        Long userId = request.getUserId();
        UserEntity user = userDao.getById(userId);
        AssertUtil.isTrue(user != null && Objects.equals(user.getUserType(), UserTypeConstant.BACKGROUND_POST_USER.getValue()), ResultCode.POST_PUBLISH_ADMIN_USER_ERROR);

        // 校验请求参数
        validateRequest(request);

        // 构建帖子实体，状态设置为 REVIEWING（审核中）
        PostEntity postEntity = buildPostEntity(request, userId);
        postEntity.setStatus(PostStatusEnum.REVIEWING);

        log.info("publishPost - 保存前的postType: {}", postEntity.getPostType());

        // 保存到数据库
        boolean saved = postDao.save(postEntity);

        log.info("publishPost - 保存后的postType: {}", postEntity.getPostType());
        AssertUtil.isTrue(saved, ResultCode.POST_SAVE_ERROR);

        // 添加布隆过滤器
        boolean add = postDetailCachePenetrationBloomFilter.add(postEntity.getId());
        AssertUtil.isTrue(add, ResultCode.POST_SAVE_ERROR);

        // 触发异步审核（使用状态机）
        postModerationService.moderatePostAsync(postEntity);

        return postEntity.getId();
    }

    @Override
    public PageResult<PostResponse> getPostList(PostQueryRequest request, List<PostStatusEnum> postStatusEnumList) {
        // 分页查询
        Page<PostEntity> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<PostEntity> resultPage = postDao.pagePosts(page, request, postStatusEnumList);
        List<PostEntity> postEntities = resultPage.getRecords();

        if (postEntities.isEmpty()) {
            return new PageResult<>(Collections.emptyList(), 0L, (long) request.getPageNum(), (long) request.getPageSize());
        }

        // 转化为响应对象
        List<PostResponse> voList = convertToResponse(postEntities);

        // 构建分页结果
        return new PageResult<>(voList, resultPage.getTotal(), resultPage.getCurrent(), resultPage.getSize());
    }

    @Override
    public PostDetailResponse getPostDetail(Long postId, List<PostStatusEnum> postStatusEnumList) {
        // 通过布隆过滤器快速判断
        AssertUtil.isTrue(postDetailCachePenetrationBloomFilter.contains(postId), ResultCode.POST_NOT_FOUND);

        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 获取执行器中获取帖子详情，传递扩展字段转换函数
        PostDetailResponse postDetail = postExecutorContext.getPostDetail(postId, userId, this::convertExtendedFields);

        // 判断是不是作者
        boolean isAuthor = Objects.equals(postDetail.getUserId(), userId);

        // 状态不在在允许的列表中，返回对应的消息
        if (!postStatusEnumList.contains(postDetail.getStatus())) {
            switch (postDetail.getStatus()) {
                case PostStatusEnum.BLOCKED -> throw new BusinessException(ResultCode.POST_BLOCKED);
                case PostStatusEnum.REVIEWING ->
                        throw new BusinessException(isAuthor ? ResultCode.POST_AUDITING : ResultCode.POST_NOT_FOUND);
                case PostStatusEnum.DELETED ->
                        throw new BusinessException(isAuthor ? ResultCode.POST_DELETED : ResultCode.POST_NOT_FOUND);
            }
        }

        // 增加浏览量
        Long viewCount = postExecutorContext.increaseViewCount(postId, userId);

        // 异步埋点：记录用户浏览行为，用于推荐算法更新用户画像
        userBehaviorService.recordBehaviorAsync(userId, UserBehaviorEntity.ActionType.VIEW, postId);

        // 积分帖可见性：免费/作者/已解锁/管理员 → 全文；否则脱敏正文
        applyUnlockVisibility(postDetail, postId, userId, isAuthor);

        // 填充浏览数、操作权限信息
        return postDetail.setIsAuthor(isAuthor)
                .setCanEdit(isAuthor)
                .setCanDelete(isAuthor)
                .setViewCount(viewCount);
    }

    /**
     * 按当前用户填充 unlockScore / unlocked，并对未解锁用户清空正文
     */
    private void applyUnlockVisibility(PostDetailResponse postDetail, Long postId, Long userId, boolean isAuthor) {
        Integer unlockScore = postDetail.getUnlockScore() == null ? 0 : postDetail.getUnlockScore();
        postDetail.setUnlockScore(unlockScore);

        boolean freePost = unlockScore <= 0;
        boolean unlocked = freePost
                || isAuthor
                || isAdminBypass(userId)
                || postUnlockDao.existsByPostIdAndUserId(postId, userId);
        postDetail.setUnlocked(unlocked);
        if (!unlocked) {
            postDetail.setContentBlocks(List.of());
        }
    }

    /**
     * SUPER_ADMIN / ADMIN 角色免解锁
     */
    private boolean isAdminBypass(Long userId) {
        List<Long> roleIds = userRoleDao.listRoleIdsByUserId(userId);
        if (roleIds == null || roleIds.isEmpty()) {
            return false;
        }
        RoleEntity superAdmin = roleDao.getOneByRoleCode(RoleEnum.SUPER_ADMIN.getRoleCode());
        RoleEntity admin = roleDao.getOneByRoleCode(RoleEnum.ADMIN.getRoleCode());
        return (superAdmin != null && roleIds.contains(superAdmin.getId()))
                || (admin != null && roleIds.contains(admin.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheDoubleDelete(key = "'alumni:post:detail:' + #postId")
    public void updatePost(Long postId, PostPublishRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 查询帖子
        PostEntity post = postDao.getById(postId);
        AssertUtil.notNull(post, ResultCode.POST_NOT_FOUND);
        AssertUtil.isTrue(PostStatusEnum.isNormal(post.getStatus()), ResultCode.POST_UPDATE_ERROR, "帖子正在审核中，请勿修改！");

        // 权限校验：只能编辑自己的帖子
        AssertUtil.isTrue(Objects.equals(post.getUserId(), userId), ResultCode.POST_NOT_AUTHORIZED_TO_EDIT);

        // 校验请求参数
        validateRequest(request);

        // 构建帖子实体(需要重新审核)
        PostEntity postEntity = buildPostEntity(request, userId);
        postEntity.setId(postId);
        // 定价仅发帖时确定，更新时强制保留原价
        postEntity.setUnlockScore(post.getUnlockScore() == null ? 0 : post.getUnlockScore());
        // 保存到数据库
        boolean updated = postDao.updateById(postEntity);
        AssertUtil.isTrue(updated, ResultCode.POST_UPDATE_ERROR, "保存失败！");

        // 状态机修改状态
        postStateMachineHandler.handleEventWithState(postId, PostStatusEnum.NORMAL, PostEventEnum.MODIFY, userId, "贴主修改内容");

        // 触发异步审核
        postModerationService.moderatePostAsync(postEntity);

        // 记录日志
        log.info("帖子更新成功：postId={}", postId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePost(Long postId) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 查询帖子
        PostEntity post = postDao.getById(postId);
        AssertUtil.isTrue(post != null && PostStatusEnum.isNormal(post.getStatus()), ResultCode.POST_NOT_FOUND);

        // 权限校验：只能编辑自己的帖子
        AssertUtil.isTrue(Objects.equals(post.getUserId(), userId), ResultCode.POST_NOT_AUTHORIZED_TO_DELETE);

        // 修改状态为删除
        post.setStatus(PostStatusEnum.DELETED);
        boolean removed = postDao.updateById(post);
        AssertUtil.isTrue(removed, ResultCode.POST_DELETE_ERROR);

        // 删除缓存
        redisClient.delete(
                CacheConstants.getPostDetailCacheKey(postId),
                CacheConstants.getPostViewCountKey(postId),
                CacheConstants.getPostLikeCountKey(postId),
                CacheConstants.getPostLikeBitmapKey(postId),
                CacheConstants.getUserLikePostsKey(userId));

        // 记录日志
        log.info("帖子删除成功：postId={}", postId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void topPost(Long postId) {
        // TODO:
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void untopPost(Long postId) {
        // TODO:
    }

    @Override
    public void likePost(Long postId) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 执行器进行点赞操作
        postExecutorContext.likePost(postId, userId);

        // 加到用户点赞的帖子集合
        redisClient.sset(CacheConstants.getUserLikePostsKey(userId), List.of(postId));

        // 异步埋点：记录用户点赞行为，用于推荐算法更新用户画像
        userBehaviorService.recordBehaviorAsync(userId, UserBehaviorEntity.ActionType.LIKE, postId);
    }

    @Override
    public void unlikePost(Long postId) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 执行器进行点赞操作
        postExecutorContext.unlikePost(postId, userId);

        // 从用户点赞的帖子集合中删除
        redisClient.srem(CacheConstants.getUserLikePostsKey(userId), postId);

        // 异步埋点：记录取消点赞行为（UNLIKE会降低该帖子对用户画像的权重影响）
        userBehaviorService.recordBehaviorAsync(userId, UserBehaviorEntity.ActionType.UNLIKE, postId);
    }

    @Override
    public PageResult<PostResponse> getMyLikedPosts(Integer pageNum, Integer pageSize) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 从Redis获取用户点赞的帖子ID集合
        String setKey = CacheConstants.getUserLikePostsKey(userId);
        Set<Long> likedPostIds = redisClient.sget(setKey, Long.class);

        // 如果Redis为空，从数据库查询
        if (likedPostIds.isEmpty()) {
            likedPostIds = rebuildUserLikePostsSet(userId);
        }

        // 如果还是空，则返回空
        if (likedPostIds.isEmpty()) {
            return new PageResult<>(Collections.emptyList(), 0L, (long) pageNum, (long) pageSize);
        }

        // 转换为List
        List<Long> postIdList = new ArrayList<>(likedPostIds);

        // 分页处理
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, postIdList.size());
        AssertUtil.isTrue(start < end && start < postIdList.size(), ResultCode.POST_MY_LIKE_ERROR);

        // 获取分页结果
        List<Long> pagedPostIds = postIdList.subList(start, end);

        // 批量查询帖子
        List<PostEntity> postEntities = postDao.listByIds(pagedPostIds);

        // 转换为VO
        List<PostResponse> voList = convertToResponse(postEntities);

        // 返回分页结果
        return new PageResult<>(voList, (long) postIdList.size(), (long) pageNum, (long) pageSize);
    }

    @Override
    public PageResult<PostResponse> getMyPublishedPosts(Integer pageNum, Integer pageSize) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 记录日志
        log.info("查询用户发布的帖子列表：userId={}, pageNum={}, pageSize={}", userId, pageNum, pageSize);

        // 分页查询用户发布的帖子
        Page<PostEntity> page = new Page<>(pageNum, pageSize);
        Page<PostEntity> resultPage = postDao.pageUserPublishedPosts(page, userId);

        // 获取帖子列表
        List<PostEntity> postEntities = resultPage.getRecords();

        // 如果是空，则返回空
        if (postEntities.isEmpty()) {
            return new PageResult<>(Collections.emptyList(), 0L, (long) pageNum, (long) pageSize);
        }

        // 转换为VO
        List<PostResponse> voList = convertToResponse(postEntities);

        // 返回分页结果
        return new PageResult<>(voList, resultPage.getTotal(), resultPage.getCurrent(), resultPage.getSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sharePost(Long postId) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        AssertUtil.notNull(postId, "帖子ID不能为空");

        // 异步埋点：记录用户分享行为，分享是强烈兴趣信号
        userBehaviorService.recordBehaviorAsync(userId, UserBehaviorEntity.ActionType.SHARE, postId);

        log.info("帖子分享埋点成功: userId={}, postId={}", userId, postId);
    }

    @Override
    public TemplateConfigInfo getTemplateDetail(String templateCode) {
        // 1. 先查缓存
        String cacheKey = CacheConstants.getTemplateDetailCacheKey(templateCode);
        TemplateConfigInfo cachedInfo = redisClient.get(cacheKey, TemplateConfigInfo.class);
        if (cachedInfo != null) {
            log.debug("模板详情缓存命中: templateCode={}", templateCode);
            return cachedInfo;
        }

        // 2. 缓存未命中，走远程调用
        log.debug("模板详情缓存未命中，调用远程服务: templateCode={}", templateCode);
        Result<TemplateConfigResponse> result = postTemplateClient.getTemplateDetail(templateCode);
        AssertUtil.isTrue(result.isSuccess(), result.getMessage());

        // 3. 获取模板详情
        TemplateConfigResponse data = result.getData();
        AssertUtil.isTrue(data != null && data.getIsEnabled(), ResultCode.POST_PUBLISH_FAIL);

        // 4. 转换为简化版响应
        TemplateConfigInfo templateInfo = TemplateConfigInfo.from(data);

        // 5. 回写缓存
        redisClient.set(cacheKey, templateInfo, CacheConstants.ExpireTime.TEMPLATE_DETAIL_EXPIRE);
        log.debug("模板详情已缓存: templateCode={}", templateCode);

        return templateInfo;
    }

    @Override
    public PageResult<PostResponse> recommendPosts(Integer pageNum, Integer pageSize) {
        // 获取推荐结果
        List<PostEntity> postEntities = recommendationService.recommendPosts(pageNum, pageSize);

        // 召回为空时直接返回，避免下游 convertToResponse 用空集合执行 WHERE id IN () 产生SQL语法错误
        if (postEntities == null || postEntities.isEmpty()) {
            return new PageResult<>(Collections.emptyList(), 0L, (long) pageNum, (long) pageSize);
        }

        // 转化为响应对象
        List<PostResponse> voList = convertToResponse(postEntities);
        // 构建分页结果
        return new PageResult<>(voList, (long) voList.size(), (long) pageNum, (long) pageSize);
    }

    @Override
    public List<Long> robotBatchPublishPosts(List<PostPublishRequest> requests) {
        AssertUtil.notEmpty(requests, "帖子列表不能为空");

        // 第一步：查询虚拟账户
        List<Long> userIds = userDao.getIdsByUserType(6);

        // 第二步：查询各认证用户的发帖数量，返回 Map<userId, 发帖数>
        // 对于从未发过帖的用户，map 中不存在该 key，默认发帖量为 0
        Map<Long, Integer> postCountMap = postDao.countPostsByUserIds(userIds);

        // 第三步：将 userIds 按发帖量从少到多排序，发帖少的用户优先被分配任务
        // getOrDefault(userId, 0) 保证从未发帖的用户排在最前面
        userIds.sort(Comparator.comparingInt(uid -> postCountMap.getOrDefault(uid, 0)));

        log.info("机器人批量发帖 - 认证用户数：{}，待发布帖子数：{}", userIds.size(), requests.size());

        List<Long> publishedPostIds = new ArrayList<>();

        for (int i = 0; i < requests.size(); i++) {
            // 第四步：轮询分配，将帖子分发给当前发帖量最少的用户
            // 取余保证多帖子时循环分配，始终从最少的用户开始
            Long targetUserId = userIds.get(i % userIds.size());
            PostPublishRequest request = requests.get(i);

            try {
                // 第五步：手动向 ThreadLocal 设置目标用户上下文，模拟该用户发帖
                // 使用 username = userId 字符串作为占位，实际业务只依赖 userId
                UserContextHolder.setContext(UserContext.builder()
                        .userId(targetUserId)
                        .username(String.valueOf(targetUserId))
                        .build());

                // 调用现有发帖逻辑（publishPost 内部会从 UserContextHolder 读取 userId）
                Long postId = postService.publishPost(request);
                publishedPostIds.add(postId);

                log.info("机器人发帖成功 - userId={}, postId={}, title={}", targetUserId, postId, request.getTitle());
            } catch (Exception e) {
                // 单条失败不中断整体流程，记录日志后继续
                log.error("机器人发帖失败 - userId={}, title={}, 原因：{}", targetUserId, request.getTitle(), e.getMessage(), e);
            } finally {
                // 第六步：每次发帖完成后立即清除当前线程的用户上下文
                // 防止用户信息泄漏到下一次迭代或其他请求
                UserContextHolder.clear();
            }

            // 同步更新内存中的排序依据（已发帖量+1），保证下一轮分配仍按最少优先
            postCountMap.merge(targetUserId, 1, Integer::sum);
            // 重新对 userIds 排序，维护最少发帖量在前的顺序
            userIds.sort(Comparator.comparingInt(uid -> postCountMap.getOrDefault(uid, 0)));
        }

        log.info("机器人批量发帖完成 - 成功：{} 条，失败：{} 条", publishedPostIds.size(), requests.size() - publishedPostIds.size());
        return publishedPostIds;
    }

    // ================================ 私有方法 ================================

    /**
     * 校验请求参数
     */
    private void validateRequest(PostPublishRequest request) {
        List<TemplateFieldInfo> extendedFields = request.getExtendedFields();
        if (extendedFields == null) {
            return;
        }
        extendedFields.forEach(field -> {
            if (field.getIsRequired()) {
                AssertUtil.isTrue(StringUtils.isNotBlank(field.getValue()),
                        ResultCode.POST_PUBLISH_FAIL, String.format("需要填写【%s】", field.getFieldName()));
            }
        });
    }

    /**
     * 将请求的扩展字段转为数据库存储格式
     * 从 Map<String, TemplateFieldInfo> 提取 value 转为 Map<String, String>
     */
    private Map<String, String> convertRequestExtendedFieldsToMap(List<TemplateFieldInfo> extendedFields) {
        return Optional.ofNullable(extendedFields)
                .map(fields -> fields.stream()
                        .filter(field -> field.getValue() != null)
                        .collect(Collectors.toMap(TemplateFieldInfo::getFieldCode, TemplateFieldInfo::getValue)))
                .orElse(null);
    }

    /**
     * 将数据库存储的扩展字段转为响应格式
     * 结合模板信息，将 Map<String, String> 转为 Map<String, TemplateFieldInfo>
     *
     * @param templateCode 模板编码
     * @param extendedFieldsMap 数据库存储的扩展字段 Map
     * @return 响应格式的扩展字段 Map
     */
    private List<TemplateFieldInfo> convertExtendedFields(String templateCode, Map<String, String> extendedFieldsMap) {
        // 如果扩展字段为空，直接返回空
        if (extendedFieldsMap == null || extendedFieldsMap.isEmpty()) {
            return List.of();
        }

        // 获取模板详情
        TemplateConfigInfo templateDetail = getTemplateDetail(templateCode);
        if (templateDetail == null || templateDetail.getFields() == null) {
            return List.of();
        }

        // 遍历字段，设置值
        List<TemplateFieldInfo> fields = templateDetail.getFields();
        for (TemplateFieldInfo field : fields) {
            field.setValue(extendedFieldsMap.get(field.getFieldCode()));
        }
        return fields;
    }

    /**
     * 构建帖子数据库实体
     */
    private PostEntity buildPostEntity(PostPublishRequest request, Long userId) {
        // 提取纯文本内容（用于搜索和摘要）
        String plainText = extractPlainText(request.getContentBlocks(), request.getExtendedFields());

        // 统计图片和视频数量
        Integer imageCount = (int) request.getContentBlocks().stream()
                .filter(block -> ContentBlockTypeEnum.IMAGE == block.getType())
                .count();
        Integer videoCount = (int) request.getContentBlocks().stream()
                .filter(block -> ContentBlockTypeEnum.VIDEO == block.getType())
                .count();

        // 预览图片
        String previewImage = request.getCover();
        // 如果没有，则从图片内容中获取
        if (StringUtils.isBlank(previewImage)) {
            previewImage = request.getContentBlocks().stream()
                    .filter(block -> ContentBlockTypeEnum.IMAGE == block.getType())
                    .findFirst()
                    .map(ContentBlock::getUrl)
                    .orElse(null);
        }
        // 如果图片没有，从视频中获取
        if (StringUtils.isBlank(previewImage)) {
            previewImage = request.getContentBlocks().stream()
                    .filter(block -> ContentBlockTypeEnum.VIDEO == block.getType())
                    .findFirst()
                    .map(ContentBlock::getCoverUrl)
                    .orElse(null);
        }

        // 转换扩展字段：将 Map<String, TemplateFieldInfo> 转为 Map<String, String>
        Map<String, String> extendedFieldsMap = convertRequestExtendedFieldsToMap(request.getExtendedFields());

        // 构建帖子实体（不使用 BeanUtil.copyProperties，因为 extendedFields 类型不同）
        PostEntity result = PostEntity.builder()
                .userId(userId)
                .classId(request.getClassId())
                .title(request.getTitle())
                .cover(previewImage)
                .content(plainText)
                .contentBlocks(request.getContentBlocks())
                .location(request.getLocation())
                .longitude(request.getLongitude())
                .latitude(request.getLatitude())
                .tags(request.getTags())
                .postType(request.getPostType())
                .extendedFieldMap(extendedFieldsMap)
                .imageCount(imageCount)
                .videoCount(videoCount)
                .unlockScore(request.getUnlockScore() == null ? 0 : Math.max(request.getUnlockScore(), 0))
                .build();
        
        log.info("buildPostEntity - 最终构建的postType: {}", result.getPostType());
        return result;
    }


    /**
     * 提取纯文本内容（用于搜索和摘要）
     */
    private String extractPlainText(List<ContentBlock> contentBlocks, List<TemplateFieldInfo> extendedFields) {
        String plainText = contentBlocks.stream()
                .filter(block -> ContentBlockTypeEnum.TEXT.equals(block.getType()))
                .map(ContentBlock::getContent)
                .collect(Collectors.joining("\n"));
        // 将扩展字段的值也加入到纯文本中（用于搜索和摘要）
        if (extendedFields != null && !extendedFields.isEmpty()) {
            String extendedFieldsText = extendedFields.stream()
                    .map(TemplateFieldInfo::getValue)
                    .filter(StringUtils::isNotBlank)
                    .collect(Collectors.joining("\n"));
            if (StringUtils.isNotBlank(extendedFieldsText)) {
                plainText = StringUtils.isNotBlank(plainText)
                        ? plainText + "\n" + extendedFieldsText
                        : extendedFieldsText;
            }
        }
        return plainText;
    }

    /**
     * 批量检查帖子是否已点赞
     */
    private Map<Long, Boolean> checkIsLikedBatch(List<Long> postIds, Long userId) {
        // 通过用户喜欢帖子set列表检查
        String userLikePostsKey = CacheConstants.getUserLikePostsKey(userId);
        Set<Long> likedPostIds = redisClient.sget(userLikePostsKey, Long.class);
        // 缓存未命中，重建缓存
        if (ObjectUtils.isEmpty(likedPostIds)) {
            likedPostIds = rebuildUserLikePostsSet(userId);
        }
        return postIds.stream().collect(Collectors.toMap(id -> id, likedPostIds::contains));
    }

    // ================================ 从DB重建缓存方法 =========================================

    /**
     * 从数据库重建用户喜欢帖子的set集合
     */
    public Set<Long> rebuildUserLikePostsSet(Long userId) {
        String userLikePostsKey = CacheConstants.getUserLikePostsKey(userId);
        List<Long> postIdsByUserId = postLikeDao.listPostIdsByUserId(userId);
        redisClient.sset(userLikePostsKey, postIdsByUserId, CacheConstants.ExpireTime.USER_LIKE_POSTS_EXPIRE);
        return Set.copyOf(postIdsByUserId);
    }

    // ================================ 实体转换方法 =========================================

    /**
     * 帖子数据库实体批量转换为帖子响应
     */
    private List<PostResponse> convertToResponse(List<PostEntity> postEntities) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 查询帖子列表的作者信息
        List<Long> userIds = postEntities.stream().map(PostEntity::getUserId).distinct().toList();
        List<UserEntity> userEntities = userDao.getListByIds(userIds);
        Map<Long, UserEntity> userMap = userEntities.stream()
                .collect(Collectors.toMap(UserEntity::getId, user -> user));

        // 批量检查是否已点赞
        List<Long> postIds = postEntities.stream().map(PostEntity::getId).toList();
        Map<Long, Boolean> longBooleanMap = checkIsLikedBatch(postIds, userId);

        // 填充内容预览
        return postEntities.stream()
                .filter(Objects::nonNull)
                .map(post -> {
                    PostResponse postResponse = BeanUtil.copyProperties(post, PostResponse.class);
                    UserEntity userEntity = userMap.get(post.getUserId());
                    Integer unlockScore = post.getUnlockScore() == null ? 0 : post.getUnlockScore();
                    String preview = unlockScore > 0
                            ? "付费内容"
                            : FindUtils.truncate(post.getContent(), 100);
                    return postResponse.setPostId(post.getId())
                            .setUserType(userEntity.getUserType())
                            .setAvatar(userEntity.getAvatar())
                            .setNickname(userEntity.getNickname())
                            .setIsLiked(longBooleanMap.get(post.getId()))
                            .setUnlockScore(unlockScore)
                            .setContentPreview(preview);
                }).toList();
    }
}

