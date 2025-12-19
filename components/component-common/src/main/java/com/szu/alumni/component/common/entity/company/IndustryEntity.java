package com.szu.alumni.component.common.entity.company;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * 行业分类实体类
 * 基于《国民经济行业分类》（GB/T 4754-2017）
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("tb_industry")
public class IndustryEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 行业代码（唯一标识）
     * 例如：A, 01, 011, 0111
     */
    @TableField("code")
    private String code;
    
    /**
     * 行业名称
     */
    @TableField("name")
    private String name;
    
    /**
     * 父级行业代码
     * 顶层节点为空
     */
    @TableField("parent_code")
    private String parentCode;
    
    /**
     * 层级
     * 1-大类(A-T), 2-中类(01-97), 3-小类(011-970), 4-细类(0111-9700)
     */
    @TableField("level")
    private Integer level;
    
    /**
     * 完整路径（用于快速查询）
     * 例如：A/01/011/0111
     */
    @TableField("full_path")
    private String fullPath;
    
    /**
     * 排序号
     */
    @TableField("sort_order")
    private Integer sortOrder;
}

