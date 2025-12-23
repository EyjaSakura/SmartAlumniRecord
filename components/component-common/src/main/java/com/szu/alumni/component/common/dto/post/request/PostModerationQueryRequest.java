package com.szu.alumni.component.common.dto.post.request;

import com.szu.alumni.component.common.enums.PostStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.util.List;

/**
 * 帖子审核查询请求（继承自 PostQueryRequest）
 * 
 * <p>功能说明：
 * <ul>
 *   <li>在基础查询条件基础上，新增状态列表筛选</li>
 *   <li>用于审核管理页面查询不同状态的帖子</li>
 * </ul>
 * 
 * @author SZU Alumni Team
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@Schema(description = "帖子审核查询请求")
public class PostModerationQueryRequest extends PostQueryRequest {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "帖子状态列表（可查询多种状态的帖子）", 
            example = "[\"REVIEWING\", \"BLOCKED\"]")
    private List<PostStatusEnum> postStatusEnumList;
}

