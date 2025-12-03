package com.szu.alumni.component.repository.dao.location.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.location.LocationEntity;
import com.szu.alumni.component.repository.dao.location.LocationDao;
import com.szu.alumni.component.repository.mapper.LocationMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

/**
 * 位置数据访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class LocationDaoImpl extends ServiceImpl<LocationMapper, LocationEntity> implements LocationDao {
    
    @Override
    public LocationEntity getByUserId(Long userId) {
        return lambdaQuery()
                .eq(LocationEntity::getUserId, userId)
                .one();
    }
    
    @Override
    public LocationEntity getVisibleByUserId(Long userId) {
        return lambdaQuery()
                .eq(LocationEntity::getUserId, userId)
                .eq(LocationEntity::getIsVisible, true)
                .one();
    }
    
    @Override
    public List<LocationEntity> listByBounds(BigDecimal minLng, BigDecimal minLat, 
                                             BigDecimal maxLng, BigDecimal maxLat) {
        return lambdaQuery()
                .eq(LocationEntity::getIsVisible, true)
                .ge(LocationEntity::getLongitude, minLng)
                .le(LocationEntity::getLongitude, maxLng)
                .ge(LocationEntity::getLatitude, minLat)
                .le(LocationEntity::getLatitude, maxLat)
                .list();
    }
    
    @Override
    public List<LocationEntity> listVisibleByCity(String city) {
        return lambdaQuery()
                .eq(LocationEntity::getIsVisible, true)
                .eq(LocationEntity::getCity, city)
                .list();
    }
    
    @Override
    public boolean saveOrUpdateByUserId(LocationEntity entity) {
        // 查询是否已存在
        LocationEntity existing = getByUserId(entity.getUserId());
        if (existing != null) {
            // 更新
            entity.setId(existing.getId());
            return updateById(entity);
        } else {
            // 新增
            return save(entity);
        }
    }
}

