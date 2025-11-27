package com.szu.alumni.component.common.entity.post;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import com.szu.alumni.component.common.handler.ContentBlockListTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 帖子实体类
 * 采用ContentBlock（内容块）结构化存储，支持图文混排
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "tb_post", autoResultMap = true)
@EqualsAndHashCode(callSuper = true)
@Schema(description = "帖子实体")
public class PostEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    // ===== 基础信息 =====

    @Schema(description = "发帖用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(description = "所属班级ID（可为空，为空表示个人动态）", example = "1")
    private Long classId;

    // ===== 内容信息（核心变化） =====

    @Schema(description = "帖子标题（可选，适用于通知公告）", example = "今天去深圳大学图书馆打卡")
    private String title;

    @Schema(description = "纯文本内容（用于搜索和生成摘要）", example = "今天天气真好，来图书馆学习啦！")
    private String content;

    @Schema(description = "内容块（JSON格式，存储结构化内容，包含文本/图片/视频）", 
            requiredMode = Schema.RequiredMode.REQUIRED)
    @TableField(typeHandler = ContentBlockListTypeHandler.class)
    private List<ContentBlock> contentBlocks;

    // ===== 地理位置信息 =====

    @Schema(description = "发帖地点", example = "深圳大学图书馆")
    private String location;

    @Schema(description = "经度", example = "113.936644")
    private BigDecimal longitude;

    @Schema(description = "纬度", example = "22.534892")
    private BigDecimal latitude;

    // ===== 帖子属性 =====

    @Schema(description = "帖子类型（1-普通动态，2-班级动态，3-通知公告）", 
            example = "1", 
            allowableValues = {"1", "2", "3"})
    private Integer postType;

    @Schema(description = "是否置顶（0-否，1-是）", 
            example = "0", 
            allowableValues = {"0", "1"})
    private Integer isTop;

    @Schema(description = "置顶时间", example = "2024-01-01 12:00:00")
    private LocalDateTime topTime;

    // ===== 统计字段 =====

    @Schema(description = "浏览次数", example = "256")
    private Integer viewCount;

    @Schema(description = "点赞数", example = "42")
    private Integer likeCount;

    @Schema(description = "评论数", example = "13")
    private Integer commentCount;

    @Schema(description = "分享数", example = "5")
    private Integer shareCount;

    @Schema(description = "图片数量（冗余字段，便于统计和筛选）", example = "2")
    private Integer imageCount;

    @Schema(description = "视频数量（冗余字段，便于统计和筛选）", example = "1")
    private Integer videoCount;

    // ===== 状态管理 =====

    @Schema(description = "状态（0-已删除，1-正常，2-已屏蔽）", 
            example = "1", 
            allowableValues = {"0", "1", "2"})
    private Integer status;
}

