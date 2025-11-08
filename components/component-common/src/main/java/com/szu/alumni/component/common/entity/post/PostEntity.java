package com.szu.alumni.component.common.entity.post;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 帖子实体类
 * 对应数据库表：tb_post
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_post")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "帖子实体")
public class PostEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "发帖用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "所属班级ID（可为空，为空表示个人动态）", example = "1")
    private Long classId;

    @Schema(description = "帖子内容", example = "分享一下今天的学习心得...", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    @Schema(description = "图片URL列表（JSON数组格式）", example = "[\"http://example.com/1.jpg\",\"http://example.com/2.jpg\"]")
    private String images;

    @Schema(description = "视频URL", example = "http://example.com/video.mp4")
    private String videoUrl;

    @Schema(description = "发帖地点", example = "深圳大学图书馆")
    private String location;

    @Schema(description = "经度", example = "113.123456")
    private BigDecimal longitude;

    @Schema(description = "纬度", example = "23.123456")
    private BigDecimal latitude;

    @Schema(description = "帖子类型（1-普通动态，2-班级动态，3-通知公告）", example = "1", allowableValues = {"1", "2", "3"})
    private Integer postType;

    @Schema(description = "是否置顶（0-否，1-是）", example = "0", allowableValues = {"0", "1"})
    private Integer isTop;

    @Schema(description = "置顶时间", example = "2024-01-01 12:00:00")
    private LocalDateTime topTime;

    @Schema(description = "浏览次数", example = "100")
    private Integer viewCount;

    @Schema(description = "点赞数", example = "50")
    private Integer likeCount;

    @Schema(description = "评论数", example = "20")
    private Integer commentCount;

    @Schema(description = "分享数", example = "10")
    private Integer shareCount;

    @Schema(description = "状态（0-已删除，1-正常，2-已屏蔽）", example = "1", allowableValues = {"0", "1", "2"})
    private Integer status;
}

