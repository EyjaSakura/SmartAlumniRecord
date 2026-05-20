package com.szu.alumni.component.common.dto.score.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户积分分页查询响应 DTO
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserScorePageResponse implements Serializable {
    
    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键 ID", example = "1")
    private Long id;

    @Schema(description = "用户 ID", example = "123")
    private Long userId;

    @Schema(description = "真实姓名", example = "张三")
    private String realName;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "可用积分", example = "500")
    private Integer availableScore;

    @Schema(description = "累计收入积分", example = "1000")
    private Integer totalIncome;

    @Schema(description = "累计支出积分", example = "500")
    private Integer totalExpend;

    @Schema(description = "创建时间", example = "2024-01-01 12:00:00")
    private java.time.LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2024-01-02 15:30:00")
    private java.time.LocalDateTime updateTime;
}
