package com.szu.alumni.component.repository.dao.location;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.location.LocationEntity;

import java.math.BigDecimal;
import java.util.List;

/**
 * 位置数据访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface LocationDao extends IService<LocationEntity> {
    
    /**
     * 根据用户ID查询位置
     * 
     * @param userId 用户ID
     * @return 位置信息
     */
    LocationEntity getByUserId(Long userId);
    
    /**
     * 根据用户ID查询位置（只查可见的）
     * 
     * @param userId 用户ID
     * @return 位置信息
     */
    LocationEntity getVisibleByUserId(Long userId);
    
    /**
     * 根据范围查询位置列表（矩形范围）
     * 
     * @param minLng 最小经度
     * @param minLat 最小纬度
     * @param maxLng 最大经度
     * @param maxLat 最大纬度
     * @return 位置列表
     */
    List<LocationEntity> listByBounds(BigDecimal minLng, BigDecimal minLat, 
                                      BigDecimal maxLng, BigDecimal maxLat);
    
    /**
     * 根据城市查询可见位置列表
     * 
     * @param city 城市
     * @return 位置列表
     */
    List<LocationEntity> listVisibleByCity(String city);
    
    /**
     * 保存或更新位置（根据 userId）
     * 
     * @param entity 位置实体
     * @return 是否成功
     */
    boolean saveOrUpdateByUserId(LocationEntity entity);
}

