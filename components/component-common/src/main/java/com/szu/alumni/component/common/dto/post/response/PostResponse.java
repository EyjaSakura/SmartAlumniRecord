package com.szu.alumni.component.common.dto.post.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 帖子视图对象（列表用）
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "帖子视图对象")
public class PostResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "帖子ID", example = "123456")
    private Long postId;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "用户信息")
    private UserInfo userInfo;

    @Schema(description = "班级ID")
    private Long classId;

    @Schema(description = "班级信息")
    private ClassInfo classInfo;

    @Schema(description = "帖子标题")
    private String title;

    @Schema(description = "内容摘要，最多100字符")
    private String contentPreview;

    @Schema(description = "第一张图片缩略图，用于列表展示")
    private String firstImage;

    @Schema(description = "图片数量统计")
    private Integer imageCount;

    @Schema(description = "视频数量统计")
    private Integer videoCount;

    @Schema(description = "发帖地点")
    private String location;

    @Schema(description = "帖子类型")
    private Integer postType;

    @Schema(description = "是否置顶")
    private Boolean isTop;

    @Schema(description = "浏览次数")
    private Integer viewCount;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "评论数")
    private Integer commentCount;

    @Schema(description = "分享数")
    private Integer shareCount;

    @Schema(description = "当前用户是否已点赞")
    private Boolean isLiked;

    @Schema(description = "创建时间")
    private String createTime;

    /**
     * 用户信息内部类
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "用户信息")
    public static class UserInfo implements Serializable {
        private Long userId;
        private String username;
        private String nickname;
        private String avatar;
    }

    /**
     * 班级信息内部类
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "班级信息")
    public static class ClassInfo implements Serializable {
        private Long classId;
        private String className;
        private Integer grade;
    }
}

