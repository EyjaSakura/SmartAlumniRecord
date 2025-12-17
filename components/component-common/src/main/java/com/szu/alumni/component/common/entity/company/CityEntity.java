package com.szu.alumni.component.common.entity.company;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.szu.alumni.component.common.entity.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serial;

/**
 * 地区城市实体类
 * 基于2025年中国行政区划（省/市/区县/街道四级）
 * 
 * @author SmartAlumniRecord
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@TableName("tb_city")
public class CityEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 地区代码（唯一标识）
     * 例如：150000000（省级）, 150100000（市级）, 150102000（区县级）, 150102001（街道级）
     */
    @TableField("code")
    private String code;
    
    /**
     * 地区名称
     */
    @TableField("name")
    private String name;
    
    /**
     * 邮政编码
     */
    @TableField("post_code")
    private String postCode;
    
    /**
     * 父级地区代码
     * 顶层节点（省级）为空
     */
    @TableField("parent_code")
    private String parentCode;
    
    /**
     * 层级
     * 1-省级, 2-市级, 3-区县级, 4-街道/乡镇级
     */
    @TableField("level")
    private Integer level;
    
    /**
     * 完整路径（用于快速查询）
     * 例如：150000000/150100000/150102000/150102001
     */
    @TableField("full_path")
    private String fullPath;
    
    /**
     * 排序号
     */
    @TableField("sort_order")
    private Integer sortOrder;
}

