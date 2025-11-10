package com.szu.alumni.component.common.entity.clazz;

import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * 班级实体类
 * 对应数据库表：tb_class
 * 注意：由于class是Java关键字，使用clazz作为包名
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_class")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "班级实体")
public class ClassEntity extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @Schema(description = "所属学院ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long collegeId;

    @Schema(description = "班级编码（唯一）", example = "CS2020-1", requiredMode = Schema.RequiredMode.REQUIRED)
    private String classCode;

    @Schema(description = "班级名称", example = "计算机2020级1班", requiredMode = Schema.RequiredMode.REQUIRED)
    private String className;

    @Schema(description = "年级（如：2020）", example = "2020", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer grade;

    @Schema(description = "专业", example = "计算机科学与技术")
    private String major;

    @Schema(description = "班级类型（1-本科，2-硕士，3-博士）", example = "1", allowableValues = {"1", "2", "3"})
    private Integer classType;

    @Schema(description = "档长用户ID", example = "123")
    private Long leaderUserId;

    @Schema(description = "成员数量", example = "50")
    private Integer memberCount;

    @Schema(description = "班级简介", example = "我们是充满活力的班级")
    private String description;

    @Schema(description = "班级封面图", example = "https://example.com/cover.jpg")
    private String coverImage;

    @Schema(description = "班级公告", example = "本周班会时间...")
    private String notice;

    @Schema(description = "状态（0-禁用，1-启用）", example = "1", allowableValues = {"0", "1"})
    private Integer status;
}

