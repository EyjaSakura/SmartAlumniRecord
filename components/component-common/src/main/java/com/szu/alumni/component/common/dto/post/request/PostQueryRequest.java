package com.szu.alumni.component.common.dto.post.request;

import com.szu.alumni.component.common.enums.PostSortByEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 帖子查询请求
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "帖子查询请求")
public class PostQueryRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "页码，从1开始", example = "1")
    @Min(value = 1, message = "页码必须大于0")
    @Builder.Default
    private Integer pageNum = 1;

    @Schema(description = "每页大小，最大100", example = "10")
    @Min(value = 1, message = "每页大小必须大于0")
    @Max(value = 100, message = "每页大小不能超过100")
    @Builder.Default
    private Integer pageSize = 10;

    @Schema(description = "排序字段：TIME -时间，HOT-热度，FOLLOW -关注", example = "TIME")
    @Builder.Default
    private PostSortByEnum sortBy = PostSortByEnum.TIME;

    @Schema(description = "班级ID筛选", example = "1")
    private Long classId;

    @Schema(description = "用户ID筛选（查某人的帖子）", example = "123")
    private Long userId;

    @Schema(description = "帖子类型筛选（NORMAL-普通动态，CLASS-班级动态，NOTICE-通知公告）", example = "NORMAL")
    private String postType;

    @Schema(description = "搜索关键词（标题+内容）", example = "图书馆")
    private String keyword;

    @Schema(description = "当前位置经度（附近帖子）", example = "113.936644")
    private BigDecimal longitude;

    @Schema(description = "当前位置纬度（附近帖子）", example = "22.534892")
    private BigDecimal latitude;

    @Schema(description = "附近范围（千米）", example = "10")
    private Integer distance;

    @Schema(description = "标签列表筛选（包含任一标签即可），获取标签项在字典（post_tag）", example = "[\"校园生活\", \"学习分享\"]")
    private List<String> tags;

    @Schema(description = "学院ID列表筛选（筛选用户所属学院与给定学院有交集的帖子）", example = "[1, 2, 3]")
    private List<Long> collegeIds;

    @Schema(description = "公司名称筛选（在帖子内容中模糊匹配）", example = "腾讯")
    private String company;
}

