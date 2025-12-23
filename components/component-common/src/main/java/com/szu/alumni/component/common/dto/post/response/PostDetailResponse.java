package com.szu.alumni.component.common.dto.post.response;

import com.szu.alumni.component.common.entity.post.ContentBlock;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.common.enums.PostTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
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
@Accessors(chain = true)
@Schema(description = "帖子详情视图对象")
public class PostDetailResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "帖子ID", example = "123456")
    private Long postId;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "班级ID")
    private Long classId;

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
    private PostTypeEnum postType;

    @Schema(description = "是否置顶")
    private Boolean isTop;

    @Schema(description = "置顶时间")
    private String topTime;

    @Schema(description = "浏览次数")
    private Long viewCount;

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
    private PostStatusEnum status;

    @Schema(description = "当前用户是否已点赞")
    private Boolean isLiked;

    @Schema(description = "是否为帖子作者")
    private Boolean isAuthor;

    @Schema(description = "是否可编辑")
    private Boolean canEdit;

    @Schema(description = "是否可删除")
    private Boolean canDelete;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "查询结果")
    private String queryResult;
}

