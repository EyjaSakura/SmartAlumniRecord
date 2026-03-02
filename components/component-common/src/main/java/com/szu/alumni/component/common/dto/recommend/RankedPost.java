package com.szu.alumni.component.common.dto.recommend;

import com.szu.alumni.component.common.entity.post.PostEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 排序后的帖子对象
 * 用于精排层，封装帖子及其综合得分
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RankedPost {

    /**
     * 帖子实体
     */
    private PostEntity post;

    /**
     * 综合得分
     */
    private Double score;

    /**
     * 召回类型（保留召回层信息）
     */
    private String recallType;

    /**
     * 得分详情（用于调试和分析）
     */
    private ScoreDetail scoreDetail;

    /**
     * 得分详情
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ScoreDetail {
        /**
         * 向量相似度得分（30%）
         */
        private Double vectorScore;

        /**
         * 社交关系得分（25%）
         */
        private Double socialScore;

        /**
         * 内容质量得分（20%）
         */
        private Double qualityScore;

        /**
         * 时效性得分（15%）
         */
        private Double timeScore;

        /**
         * 多样性得分（10%）
         */
        private Double diversityScore;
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
