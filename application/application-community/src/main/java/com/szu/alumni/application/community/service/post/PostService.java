package com.szu.alumni.application.community.service.post;

import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.dto.post.common.TemplateConfigInfo;
import com.szu.alumni.component.common.dto.post.request.PostPublishAdminRequest;
import com.szu.alumni.component.common.dto.post.request.PostPublishRequest;
import com.szu.alumni.component.common.dto.post.request.PostQueryRequest;
import com.szu.alumni.component.common.dto.post.response.PostDetailResponse;
import com.szu.alumni.component.common.dto.post.response.PostResponse;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import jakarta.validation.Valid;

import java.util.List;

/**
 * 帖子服务接口
 * 提供帖子的增删改查、点赞、评论等功能
 * 
 * @author SmartAlumniRecord
 */
public interface PostService {

    /**
     * 发布帖子
     * 
     * @param request 发布帖子请求
     * @return 帖子ID
     */
    Long publishPost(PostPublishRequest request);

    /**
     * 管理员发布帖子
     *
     * @param request 帖子请求
     * @return 帖子ID
     */
    Long publishPostAdmin(PostPublishAdminRequest request);

    /**
     * 查询帖子列表（分页）
     *
     * @param request 查询条件
     * @param postStatusEnumList 帖子状态
     * @return 帖子列表（分页）
     */
    PageResult<PostResponse> getPostList(PostQueryRequest request, List<PostStatusEnum> postStatusEnumList);

    /**
     * 查询帖子详情
     *
     * @param postId             帖子ID
     * @param postStatusEnumList 允许的帖子状态
     * @return 帖子详情
     */
    PostDetailResponse getPostDetail(Long postId, List<PostStatusEnum> postStatusEnumList);

    /**
     * 更新帖子
     * 
     * @param postId 帖子ID
     * @param request 更新内容
     */
    void updatePost(Long postId, PostPublishRequest request);

    /**
     * 删除帖子
     * 
     * @param postId 帖子ID
     */
    void deletePost(Long postId);

    /**
     * 置顶帖子
     * 
     * @param postId 帖子ID
     */
    void topPost(Long postId);

    /**
     * 取消置顶
     * 
     * @param postId 帖子ID
     */
    void untopPost(Long postId);

    /**
     * 点赞帖子
     * 
     * @param postId 帖子ID
     */
    void likePost(Long postId);

    /**
     * 取消点赞
     * 
     * @param postId 帖子ID
     */
    void unlikePost(Long postId);

    /**
     * 查询我的点赞列表
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 点赞的帖子列表
     */
    PageResult<PostResponse> getMyLikedPosts(Integer pageNum, Integer pageSize);

    /**
     * 查询我发布的帖子列表
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 我发布的帖子列表
     */
    PageResult<PostResponse> getMyPublishedPosts(Integer pageNum, Integer pageSize);

    /**
     * 分享帖子
     * 
     * @param postId 帖子ID
     */
    void sharePost(Long postId);

    /**
     * 获取模板详情
     * 
     * @param templateCode 模板编码
     * @return 模板详情
     */
    TemplateConfigInfo getTemplateDetail(String templateCode);

    /**
     * 推荐帖子
     *
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 推荐的帖子列表
     */
    PageResult<PostResponse> recommendPosts(Integer pageNum, Integer pageSize);

    /**
     * 机器人批量发帖
     * 查询所有已认证用户，按发帖量少的优先分配帖子，模拟用户发帖行为
     *
     * @param requests 帖子请求列表（机器人提供的帖子内容）
     * @return 成功发布的帖子ID列表
     */
    List<Long> robotBatchPublishPosts(List<PostPublishRequest> requests);
}

