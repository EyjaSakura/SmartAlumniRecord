package com.szu.alumni.component.common.entity.post;

import com.szu.alumni.component.common.enums.ContentBlockTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 内容块
 * 支持文本、图片、视频三种类型
 * 用于实现帖子内容的结构化存储，支持图文混排
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "内容块")
public class ContentBlock implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 内容块类型：text-文本，image-图片，video-视频
     */
    @Schema(description = "内容块类型", 
            requiredMode = Schema.RequiredMode.REQUIRED,
            allowableValues = {"text", "image", "video"},
            example = "text")
    @NotNull(message = "内容块类型不能为空")
    private ContentBlockTypeEnum type;

    /**
     * 排序顺序，从1开始
     */
    @Schema(description = "排序顺序，从1开始", 
            requiredMode = Schema.RequiredMode.REQUIRED,
            example = "1")
    private Integer order;

    // ===== 文本块字段 =====

    /**
     * 文本内容（type=text时使用）
     */
    @Schema(description = "文本内容（仅当type=text时使用）", 
            example = "今天天气真好...")
    @Size(max = 5000, message = "文本内容不能超过5000字符")
    private String content;

    // ===== 图片块字段 =====

    /**
     * 资源URL（type=image/video时使用）
     */
    @Schema(description = "资源URL（当type=image或video时使用）",
            example = "https://cdn.example.com/images/abc123.jpg")
    private String url;

    /**
     * 缩略图URL（type=image时使用）
     */
    @Schema(description = "缩略图URL（仅当type=image时使用）",
            example = "https://cdn.example.com/images/abc123_thumb.jpg")
    private String thumbnail;

    /**
     * 宽度（像素）
     */
    @Schema(description = "宽度（像素）", 
            example = "1080")
    private Integer width;

    /**
     * 高度（像素）
     */
    @Schema(description = "高度（像素）", 
            example = "1920")
    private Integer height;

    /**
     * 文件大小（字节）
     */
    @Schema(description = "文件大小（字节）", 
            example = "2048576")
    private Long fileSize;

    // ===== 视频块字段 =====

    /**
     * 视频封面URL（type=video时使用）
     */
    @Schema(description = "视频封面URL（仅当type=video时使用）",
            example = "https://cdn.example.com/videos/abc123_cover.jpg")
    private String coverUrl;

    /**
     * 视频时长（秒）
     */
    @Schema(description = "视频时长（秒）", 
            example = "30")
    private Integer duration;
}

