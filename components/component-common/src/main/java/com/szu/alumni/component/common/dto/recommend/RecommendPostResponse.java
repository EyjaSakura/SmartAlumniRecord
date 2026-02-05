package com.szu.alumni.component.common.dto.recommend;

import com.szu.alumni.component.common.dto.post.response.PostResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;

/**
 * 推荐帖子响应对象
 * 扩展PostResponse，增加推荐相关信息
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Schema(description = "推荐帖子响应")
public class RecommendPostResponse extends PostResponse {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "召回类型", example = "VECTOR", 
            allowableValues = {"VECTOR", "FRIEND", "HOT", "TAG", "CLASS"})
    private String recallType;

    @Schema(description = "推荐得分（调试用）", example = "0.85")
    private Double recommendScore;

    @Schema(description = "推荐原因", example = "基于您的兴趣")
    private String recommendReason;

    @Schema(description = "推荐时间戳", example = "1704096000000")
    private Long recommendTimestamp;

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
     * 从PostResponse创建
     */
    public static RecommendPostResponse from(PostResponse postResponse, 
                                             String recallType, 
                                             Double recommendScore) {
        RecommendPostResponse response = new RecommendPostResponse();
        // 复制基础字段
        response.setPostId(postResponse.getPostId());
        response.setUserId(postResponse.getUserId());
        response.setClassId(postResponse.getClassId());
        response.setTitle(postResponse.getTitle());
        response.setCover(postResponse.getCover());
        response.setContentPreview(postResponse.getContentPreview());
        response.setLocation(postResponse.getLocation());
        response.setPostType(postResponse.getPostType());
        response.setExtendedFields(postResponse.getExtendedFields());
        response.setIsTop(postResponse.getIsTop());
        response.setViewCount(postResponse.getViewCount());
        response.setLikeCount(postResponse.getLikeCount());
        response.setCommentCount(postResponse.getCommentCount());
        response.setShareCount(postResponse.getShareCount());
        response.setIsLiked(postResponse.getIsLiked());
        response.setStatus(postResponse.getStatus());
        response.setTags(postResponse.getTags());
        response.setCreateTime(postResponse.getCreateTime());
        response.setUpdateTime(postResponse.getUpdateTime());
        response.setUserInfo(postResponse.getUserInfo());
        
        // 设置推荐相关字段
        response.setRecallType(recallType);
        response.setRecommendScore(recommendScore);
        response.setRecommendTimestamp(System.currentTimeMillis());
        
        // 设置推荐原因
        response.setRecommendReason(getRecommendReasonText(recallType));
        
        return response;
    }

    /**
     * 获取推荐原因文本
     */
    private static String getRecommendReasonText(String recallType) {
        return switch (recallType) {
            case RecallType.VECTOR -> "基于您的兴趣偏好";
            case RecallType.FRIEND -> "您的好友发布的动态";
            case RecallType.HOT -> "热门内容";
            case RecallType.TAG -> "您可能感兴趣的标签";
            case RecallType.CLASS -> "您的同班同学发布";
            default -> "为您推荐";
        };
    }
}
