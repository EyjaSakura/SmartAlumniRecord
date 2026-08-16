package com.szu.alumni.component.common.dto.post.response;

import com.szu.alumni.component.common.dto.post.common.TemplateFieldInfo;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 帖子视图对象（列表用）
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(description = "帖子视图对象")
public class PostResponse implements Serializable {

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

    @Schema(description = "封面")
    private String cover;

    @Schema(description = "内容摘要，最多100字符")
    private String contentPreview;

    @Schema(description = "发帖地点")
    private String location;

    @Schema(description = "帖子类型/模板编码（如：NORMAL-普通动态，MARKET-闲置集市，ACTIVITY-活动招募等）", example = "NORMAL")
    private String postType;

    @Schema(description = "扩展字段，key为字段编码，value为字段信息（包含用户填写的值）")
    private Map<String, TemplateFieldInfo> extendedFields;

    @Schema(description = "是否置顶（0-否，1-是）")
    private Integer isTop;

    @Schema(description = "浏览次数")
    private Integer viewCount;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "评论数")
    private Integer commentCount;

    @Schema(description = "分享数")
    private Integer shareCount;

    @Schema(description = "积分帖解锁价格（0表示免费）", example = "30")
    private Integer unlockScore;

    @Schema(description = "当前用户是否已点赞")
    private Boolean isLiked;

    @Schema(description = "状态（DELETED-已删除，NORMAL-正常，BLOCKED-已屏蔽，REVIEWING-审核中）",
            example = "NORMAL",
            allowableValues = {"DELETED", "NORMAL", "BLOCKED", "REVIEWING"})
    private PostStatusEnum status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "昵称", example = "张三")
    private String nickname;

    @Schema(description = "头像URL", example = "https://example.com/avatar.jpg")
    private String avatar;

    @Schema(description = "用户类型（1-学生，2-教师，3-校友 4-游客 5-管理员）", example = "1", allowableValues = {"1", "2", "3", "4", "5"})
    private Integer userType;

    @Schema(description = "标签列表，获取标签项在字典（post_tag）", example = "[\"校园生活\", \"学习分享\"]")
    private List<String> tags;
}

