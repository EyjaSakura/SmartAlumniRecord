package com.szu.alumni.component.common.dto.post.request;

import com.szu.alumni.component.common.dto.post.common.TemplateFieldInfo;
import com.szu.alumni.component.common.entity.post.ContentBlock;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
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
 * 发布帖子请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "发布帖子请求")
public class PostPublishRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "帖子标题", example = "今天去深圳大学图书馆打卡")
    @Size(max = 100, message = "标题长度不能超过100字符")
    @NotEmpty(message = "帖子标题不能为空")
    private String title;

    @Schema(description = "封面图片", example = "https://example.com/cover.jpg")
    @Size(max = 500, message = "封面图片链接长度不能超过500字符")
    private String cover;

    @Schema(description = "内容块数组", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "内容块不能为空")
    @Size(min = 1, max = 20, message = "内容块数量应在1-20之间")
    @Valid
    private List<ContentBlock> contentBlocks;

    @Schema(description = "所属班级ID", example = "1")
    private Long classId;

    @Schema(description = "帖子类型/模板编码（如：NORMAL-普通动态，MARKET-闲置集市，ACTIVITY-活动招募等）", example = "NORMAL")
    @NotNull(message = "帖子类型不能为空")
    private String postType;

    @Schema(description = "扩展字段，TemplateFieldInfo为字段信息，TemplateFieldInfo.value是值")
    private List<TemplateFieldInfo> extendedFields;

    @Schema(description = "发帖地点", example = "深圳大学图书馆")
    private String location;

    @Schema(description = "经度", example = "113.936644")
    private BigDecimal longitude;

    @Schema(description = "纬度", example = "22.534892")
    private BigDecimal latitude;

    @Schema(description = "标签列表，获取标签项在字典（post_tag）", example = "[\"校园生活\", \"学习分享\"]")
    private List<String> tags;

    @Schema(description = "积分帖解锁价格（0或不传表示免费）", example = "30")
    @Min(value = 0, message = "解锁价格不能为负数")
    private Integer unlockScore;
}

