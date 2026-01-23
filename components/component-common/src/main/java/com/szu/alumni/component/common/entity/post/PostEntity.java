package com.szu.alumni.component.common.entity.post;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.dto.post.common.TemplateFieldInfo;
import com.szu.alumni.component.common.entity.BaseEntity;
import com.szu.alumni.component.common.enums.PostStatusEnum;
import com.szu.alumni.component.common.handler.ContentBlockListTypeHandler;
import com.szu.alumni.component.common.handler.StringListTypeHandler;
import com.szu.alumni.component.common.handler.TemplateFieldMapTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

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
@Accessors(chain = true)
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

    @Schema(description = "封面图片", example = "https://example.com/cover.jpg")
    private String cover;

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

    // ===== 标签信息 =====

    @Schema(description = "标签列表（JSON格式），获取标签项在字典（post_tag）", example = "[\"校园生活\", \"学习分享\"]")
    @TableField(value = "tags", typeHandler = StringListTypeHandler.class)
    private List<String> tags;

    // ===== 帖子属性 =====

    @Schema(description = "帖子类型/模板编码（如：NORMAL-普通动态，MARKET-闲置集市，ACTIVITY-活动招募等）", 
            example = "NORMAL")
    @Builder.Default
    private String postType = "NORMAL";

    @Schema(description = "扩展字段（JSON格式），key为字段编码，value为字段信息（包含用户填写的值）")
    @TableField(typeHandler = TemplateFieldMapTypeHandler.class)
    private Map<String, TemplateFieldInfo> extendedFields;

    @Schema(description = "是否置顶（0-否，1-是）", 
            example = "0", 
            allowableValues = {"0", "1"})
    @Builder.Default
    private Integer isTop = 0;

    @Schema(description = "置顶时间", example = "2024-01-01 12:00:00")
    private LocalDateTime topTime;

    // ===== 统计字段 =====

    @Schema(description = "浏览次数", example = "256")
    @Builder.Default
    private Long viewCount = 0L;

    @Schema(description = "点赞数", example = "42")
    @Builder.Default
    private Integer likeCount = 0;

    @Schema(description = "评论数", example = "13")
    @Builder.Default
    private Integer commentCount = 0;

    @Schema(description = "分享数", example = "5")
    @Builder.Default
    private Integer shareCount = 0;

    @Schema(description = "图片数量（冗余字段，便于统计和筛选）", example = "2")
    @Builder.Default
    private Integer imageCount = 0;

    @Schema(description = "视频数量（冗余字段，便于统计和筛选）", example = "1")
    @Builder.Default
    private Integer videoCount = 0;

    // ===== 状态管理 =====

    @Schema(description = "状态（DELETED-已删除，NORMAL-正常，BLOCKED-已屏蔽，REVIEWING-审核中）", 
            example = "NORMAL", 
            allowableValues = {"DELETED", "NORMAL", "BLOCKED", "REVIEWING"})
    @Builder.Default
    private PostStatusEnum status = PostStatusEnum.REVIEWING;
}

