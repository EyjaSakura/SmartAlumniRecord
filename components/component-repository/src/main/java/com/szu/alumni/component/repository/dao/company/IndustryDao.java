package com.szu.alumni.component.repository.dao.company;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.company.IndustryEntity;

import java.util.List;

/**
 * 行业分类 DAO 接口
 * 
 * @author SmartAlumniRecord
 */
public interface IndustryDao extends IService<IndustryEntity> {
    
    /**
     * 根据父级代码查询子行业
     * 
     * @param parentCode 父级代码
     * @return 子行业列表
     */
    List<IndustryEntity> listByParentCode(String parentCode);
    
    /**
     * 根据层级查询行业
     * 
     * @param level 层级
     * @return 行业列表
     */
    List<IndustryEntity> listByLevel(Integer level);
    
    /**
     * 根据代码查询行业
     * 
     * @param code 行业代码
     * @return 行业实体
     */
    IndustryEntity getByCode(String code);
    
    /**
     * 关键字搜索行业（模糊匹配名称或代码）
     * 
     * @param keyword 关键词
     * @return 行业列表
     */
    List<IndustryEntity> searchByKeyword(String keyword);
    
    /**
     * 批量插入行业数据
     * 
     * @param entities 行业实体列表
     * @return 是否成功
     */
    boolean batchInsert(List<IndustryEntity> entities);
    
    /**
     * 清空所有数据
     * 
     * @return 是否成功
     */
    boolean truncate();
}
