package com.szu.alumni.component.common.dto.recommend;

import com.szu.alumni.component.common.entity.post.PostEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 帖子候选对象
 * 用于召回层，封装召回的帖子及其元信息
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostCandidate {

    /**
     * 帖子实体
     */
    private PostEntity post;

    /**
     * 召回类型
     * VECTOR - 向量召回
     * FRIEND - 好友动态召回
     * HOT - 热门内容召回
     * TAG - 标签召回
     * CLASS - 班级召回
     */
    private String recallType;

    /**
     * 召回得分
     * 用于后续精排时参考
     */
    private Double recallScore;

    /**
     * 召回原因（可选，用于调试）
     */
    private String recallReason;

    /**
     * 召回时间戳
     */
    @Builder.Default
    private Long timestamp = System.currentTimeMillis();

    /**
     * 召回类型枚举
     */
    public static class RecallType {
        public static final String VECTOR = "VECTOR";
        public static final String FRIEND = "FRIEND";
        public static final String HOT = "HOT";
        public static final String TAG = "TAG";
        public static final String CLASS = "CLASS";
    }

    /**
     * 创建候选对象
     * 
     * @param post 帖子实体
     * @param recallType 召回类型
     * @param recallScore 召回得分
     * @return 候选对象
     */
    public static PostCandidate of(PostEntity post, String recallType, Double recallScore) {
        return PostCandidate.builder()
            .post(post)
            .recallType(recallType)
            .recallScore(recallScore)
            .build();
    }

    /**
     * 获取帖子ID
     */
    public Long getPostId() {
        return post != null ? post.getId() : null;
    }

    /**
     * 获取用户ID
     */
    public Long getUserId() {
        return post != null ? post.getUserId() : null;
    }
}
