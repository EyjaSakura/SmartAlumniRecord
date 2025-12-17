package com.szu.alumni.component.repository.dao.company;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.company.CityEntity;

import java.util.List;

/**
 * 地区城市 DAO 接口
 * 
 * @author SmartAlumniRecord
 */
public interface CityDao extends IService<CityEntity> {
    
    /**
     * 根据父级代码查询子地区
     * 
     * @param parentCode 父级代码
     * @return 子地区列表
     */
    List<CityEntity> listByParentCode(String parentCode);
    
    /**
     * 根据层级查询地区
     * 
     * @param level 层级
     * @return 地区列表
     */
    List<CityEntity> listByLevel(Integer level);
    
    /**
     * 根据代码查询地区
     * 
     * @param code 地区代码
     * @return 地区实体
     */
    CityEntity getByCode(String code);
    
    /**
     * 关键字搜索地区（模糊匹配名称或代码）
     * 
     * @param keyword 关键词
     * @return 地区列表
     */
    List<CityEntity> searchByKeyword(String keyword);
    
    /**
     * 批量插入地区数据
     * 
     * @param entities 地区实体列表
     * @return 是否成功
     */
    boolean batchInsert(List<CityEntity> entities);
    
    /**
     * 清空所有数据
     * 
     * @return 是否成功
     */
    boolean truncate();
}
