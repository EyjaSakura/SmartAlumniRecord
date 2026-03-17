package com.szu.alumni.application.community.strategy.post;

import com.szu.alumni.component.common.dto.post.common.TemplateFieldInfo;
import com.szu.alumni.component.common.dto.post.response.PostDetailResponse;
import com.szu.alumni.component.common.enums.PostHeadEnum;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * 帖子执行器策略接口
 * 定义冷帖和热帖的不同处理逻辑
 * 
 * @author SmartAlumniRecord
 */
public interface PostExecutor {

    /**
     * 获取帖子类型标识（冷帖/热帖）
     * 
     * @return 帖子类型
     */
    PostHeadEnum getPostHead();

    /**
     * 查询帖子详情
     *
     * @param postId 帖子ID
     * @param userId 用户ID
     * @param extendedFieldsConverter 扩展字段转换函数
     * @return 帖子详情
     */
    PostDetailResponse getPostDetail(Long postId, Long userId, 
                                     BiFunction<String, Map<String, String>, List<TemplateFieldInfo>> extendedFieldsConverter);

    /**
     * 点赞帖子
     * 
     * @param postId 帖子ID
     * @param userId 用户ID
     */
    void likePost(Long postId, Long userId);

    /**
     * 取消点赞
     * 
     * @param postId 帖子ID
     * @param userId 用户ID
     */
    void unlikePost(Long postId, Long userId);

    /**
     * 增加帖子浏览量
     *
     * @param postId 帖子ID
     * @param userId 用户ID
     * @return 帖子浏览量
     */
    Long increaseViewCount(Long postId, Long userId);
}
