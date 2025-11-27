package com.szu.alumni.component.common.dto.post.response;

import com.szu.alumni.component.common.entity.post.ContentBlock;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 帖子详情视图对象
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "帖子详情视图对象")
public class PostDetailResponse implements Serializable {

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

    @Schema(description = "内容块数组")
    private List<ContentBlock> contentBlocks;

    @Schema(description = "发帖地点")
    private String location;

    @Schema(description = "经度")
    private BigDecimal longitude;

    @Schema(description = "纬度")
    private BigDecimal latitude;

    @Schema(description = "帖子类型")
    private Integer postType;

    @Schema(description = "是否置顶")
    private Boolean isTop;

    @Schema(description = "置顶时间")
    private String topTime;

    @Schema(description = "浏览次数")
    private Integer viewCount;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "评论数")
    private Integer commentCount;

    @Schema(description = "分享数")
    private Integer shareCount;

    @Schema(description = "图片数量")
    private Integer imageCount;

    @Schema(description = "视频数量")
    private Integer videoCount;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "当前用户是否已点赞")
    private Boolean isLiked;

    @Schema(description = "是否为帖子作者")
    private Boolean isAuthor;

    @Schema(description = "是否可编辑")
    private Boolean canEdit;

    @Schema(description = "是否可删除")
    private Boolean canDelete;

    @Schema(description = "创建时间")
    private String createTime;

    @Schema(description = "更新时间")
    private String updateTime;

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
        private String realName;
        private String major;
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

