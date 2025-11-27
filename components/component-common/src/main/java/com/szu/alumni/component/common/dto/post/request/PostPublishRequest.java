package com.szu.alumni.component.common.dto.post.request;

import com.szu.alumni.component.common.entity.post.ContentBlock;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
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

    @Schema(description = "帖子标题（可选）", example = "今天去深圳大学图书馆打卡")
    @Size(max = 100, message = "标题长度不能超过100字符")
    private String title;

    @Schema(description = "内容块数组", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "内容块不能为空")
    @Size(min = 1, max = 20, message = "内容块数量应在1-20之间")
    @Valid
    private List<ContentBlock> contentBlocks;

    @Schema(description = "所属班级ID", example = "1")
    private Long classId;

    @Schema(description = "帖子类型（1-普通动态，2-班级动态，3-通知公告）", example = "1")
    private Integer postType;

    @Schema(description = "发帖地点", example = "深圳大学图书馆")
    private String location;

    @Schema(description = "经度", example = "113.936644")
    private BigDecimal longitude;

    @Schema(description = "纬度", example = "22.534892")
    private BigDecimal latitude;
}

