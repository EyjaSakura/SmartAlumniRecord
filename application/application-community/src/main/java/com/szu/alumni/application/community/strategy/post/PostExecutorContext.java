package com.szu.alumni.application.community.strategy.post;

import com.szu.alumni.application.community.service.post.PostHotColdJudgeService;
import com.szu.alumni.component.common.dto.post.response.PostDetailResponse;
import com.szu.alumni.component.common.enums.PostHeadEnum;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 帖子执行器上下文
 * 负责根据帖子冷热状态选择合适的执行器
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PostExecutorContext {

    private final List<PostExecutor> executors;
    private final PostHotColdJudgeService postHotColdJudgeService;
    
    /**
     * 执行器映射表（懒加载）
     */
    private Map<PostHeadEnum, PostExecutor> executorMap;

    /**
     * 根据帖子ID选择执行器
     * 
     * @param postId 帖子ID
     * @return 对应的执行器
     */
    public PostExecutor selectExecutor(Long postId) {
        // 判断帖子是否为热帖
        boolean isHot = postHotColdJudgeService.isMarkedAsHotPost(postId);
        PostHeadEnum postType = isHot ? PostHeadEnum.HOT_POST : PostHeadEnum.COLD_POST;
        
        // 获取对应的执行器
        return getExecutorMap().get(postType);
    }

    /**
     * 查询帖子详情（自动选择执行器）
     * 
     * @param postId 帖子ID
     * @return 帖子详情
     */
    public PostDetailResponse getPostDetail(Long postId) {
        // 选择执行器
        PostExecutor executor = selectExecutor(postId);
        
        // 执行查询
        log.debug("使用{}执行器查询帖子详情：postId={}", executor.getPostHead().getDesc(), postId);
        return executor.getPostDetail(postId);
    }

    /**
     * 点赞帖子（自动选择执行器）
     * 
     * @param postId 帖子ID
     * @param userId 用户ID
     */
    public void likePost(Long postId, Long userId) {
        // 选择执行器
        PostExecutor executor = selectExecutor(postId);
        
        // 执行点赞
        log.debug("使用{}执行器点赞帖子：postId={}, userId={}", executor.getPostHead().getDesc(), postId, userId);
        executor.likePost(postId, userId);
    }

    /**
     * 取消点赞（自动选择执行器）
     * 
     * @param postId 帖子ID
     * @param userId 用户ID
     */
    public void unlikePost(Long postId, Long userId) {
        // 选择执行器
        PostExecutor executor = selectExecutor(postId);
        
        // 执行取消点赞
        log.debug("使用{}执行器取消点赞：postId={}, userId={}", executor.getPostHead().getDesc(), postId, userId);
        executor.unlikePost(postId, userId);
    }

    /**
     * 增加浏览量（自动选择执行器）
     * 
     * @param postId 帖子ID
     */
    public void increaseViewCount(Long postId) {
        // 选择执行器
        PostExecutor executor = selectExecutor(postId);
        
        // 执行增加浏览量
        executor.increaseViewCount(postId);
    }

    /**
     * 获取执行器映射表（懒加载）
     * 
     * @return 执行器映射表
     */
    private Map<PostHeadEnum, PostExecutor> getExecutorMap() {
        if (executorMap == null) {
            // 将执行器列表转换为Map（根据PostHeadEnum分组）
            executorMap = executors.stream()
                    .collect(Collectors.toMap(PostExecutor::getPostHead, Function.identity()));
            
            log.info("帖子执行器映射表初始化完成，共{}个执行器", executorMap.size());
        }
        return executorMap;
    }
}
