package com.szu.alumni.component.common.dto.post.request;

import com.szu.alumni.component.common.entity.post.ContentBlock;
import com.szu.alumni.component.common.enums.PostTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 更新帖子请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "更新帖子请求")
public class PostUpdateRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "帖子ID", example = "123456")
    @NotNull(message = "帖子ID不能为空")
    private Long postId;

    @Schema(description = "帖子标题（可选）", example = "更新后的标题")
    @Size(max = 100, message = "标题长度不能超过100字符")
    private String title;

    @Schema(description = "封面图片", example = "https://example.com/cover.jpg")
    @Size(max = 500, message = "封面图片链接长度不能超过500字符")
    private String cover;

    @Schema(description = "内容块数组", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "内容块不能为空")
    @Size(min = 1, max = 20, message = "内容块数量应在1-20之间")
    @Valid
    private List<ContentBlock> contentBlocks;

    @Schema(description = "帖子类型（NORMAL-普通动态，CLASS-班级动态，NOTICE-通知公告）", example = "NORMAL")
    @NotNull(message = "帖子类型不能为空")
    private PostTypeEnum postType;

    @Schema(description = "发帖地点", example = "新的地点")
    private String location;

    @Schema(description = "经度", example = "113.936644")
    private BigDecimal longitude;

    @Schema(description = "纬度", example = "22.534892")
    private BigDecimal latitude;
}

