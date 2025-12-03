package com.szu.alumni.application.community.service.location.impl;

import cn.hutool.core.bean.BeanUtil;
import com.szu.alumni.application.community.service.location.LocationService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.location.request.*;
import com.szu.alumni.component.common.dto.location.response.AlumniLocationResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.entity.location.LocationEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.utils.GeoUtils;
import com.szu.alumni.component.repository.dao.location.LocationDao;
import com.szu.alumni.component.repository.dao.user.UserDao;
import com.szu.alumni.framework.auth.context.UserContextHolder;
import com.szu.alumni.framework.base.response.ResultCode;
import com.szu.alumni.framework.base.util.AssertUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 位置服务实现类
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LocationServiceImpl implements LocationService {
    
    private final LocationDao locationDao;
    private final UserDao userDao;
    private final RedisClient redisClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addLocation(LocationUpdateRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        // 检查用户是否已有位置信息
        LocationEntity existing = locationDao.getByUserId(userId);
        AssertUtil.isTrue(existing == null, ResultCode.LOCATION_ALREADY_EXISTS);
        
        // 验证坐标有效性
        AssertUtil.isTrue(
            GeoUtils.isValidCoordinate(request.getLongitude().doubleValue(), request.getLatitude().doubleValue()),
            ResultCode.LOCATION_COORDINATE_INVALID
        );
        
        // 记录日志
        log.info("添加用户位置：userId={}, lng={}, lat={}, city={}", 
            userId, request.getLongitude(), request.getLatitude(), request.getCity());
        
        // 构建位置实体
        LocationEntity entity = BeanUtil.copyProperties(request, LocationEntity.class);
        entity.setUserId(userId);
        entity.setIsVisible(true); // 默认可见
        
        // 计算模糊位置
        double[] fuzzyCoords = GeoUtils.fuzzyLocation(
            request.getLongitude().doubleValue(),
            request.getLatitude().doubleValue(),
            request.getVisibilityLevel().getValue()
        );
        entity.setFuzzyLongitude(BigDecimal.valueOf(fuzzyCoords[0]));
        entity.setFuzzyLatitude(BigDecimal.valueOf(fuzzyCoords[1]));
        
        // 保存到数据库
        boolean saved = locationDao.save(entity);
        AssertUtil.isTrue(saved, ResultCode.LOCATION_SAVE_ERROR);
        
        // 同步到 Redis GEO
        syncToRedisGeo(userId, request.getLongitude().doubleValue(), request.getLatitude().doubleValue());
        
        log.info("位置添加成功：userId={}", userId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateLocation(LocationUpdateRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        // 检查用户是否已有位置信息
        LocationEntity existing = locationDao.getByUserId(userId);
        AssertUtil.notNull(existing, ResultCode.LOCATION_NOT_FOUND);
        
        // 验证坐标有效性
        AssertUtil.isTrue(
            GeoUtils.isValidCoordinate(request.getLongitude().doubleValue(), request.getLatitude().doubleValue()),
            ResultCode.LOCATION_COORDINATE_INVALID
        );
        
        // 记录日志
        log.info("更新用户位置：userId={}, lng={}, lat={}, city={}", 
            userId, request.getLongitude(), request.getLatitude(), request.getCity());
        
        // 构建位置实体（保留原有ID）
        LocationEntity entity = BeanUtil.copyProperties(request, LocationEntity.class);
        entity.setId(existing.getId());
        entity.setUserId(userId);
        entity.setIsVisible(existing.getIsVisible()); // 保持原有可见性设置
        
        // 计算模糊位置
        double[] fuzzyCoords = GeoUtils.fuzzyLocation(
            request.getLongitude().doubleValue(),
            request.getLatitude().doubleValue(),
            request.getVisibilityLevel().getValue()
        );
        entity.setFuzzyLongitude(BigDecimal.valueOf(fuzzyCoords[0]));
        entity.setFuzzyLatitude(BigDecimal.valueOf(fuzzyCoords[1]));
        
        // 更新数据库
        boolean updated = locationDao.updateById(entity);
        AssertUtil.isTrue(updated, ResultCode.LOCATION_UPDATE_ERROR);
        
        // 同步到 Redis GEO
        syncToRedisGeo(userId, request.getLongitude().doubleValue(), request.getLatitude().doubleValue());
        
        log.info("位置更新成功：userId={}", userId);
    }
    
    @Override
    public PageResult<AlumniLocationResponse> getNearbyAlumni(NearbyAlumniRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        log.info("查询附近校友：userId={}, lng={}, lat={}, radius={}", 
            userId, request.getLongitude(), request.getLatitude(), request.getRadius());
        
        // 方案1：优先从 Redis GEO 查询（性能更好）
        List<Long> nearbyUserIds = queryFromRedisGeo(
            request.getLongitude().doubleValue(),
            request.getLatitude().doubleValue(),
            request.getRadius()
        );
        
        // 如果 Redis 没有数据，从数据库查询
        if (nearbyUserIds.isEmpty()) {
            nearbyUserIds = queryFromDatabase(request);
        }
        
        // 过滤掉当前用户
        nearbyUserIds = nearbyUserIds.stream()
            .filter(id -> !id.equals(userId))
            .collect(Collectors.toList());
        
        // 分页处理
        int start = (request.getPageNum() - 1) * request.getPageSize();
        int end = Math.min(start + request.getPageSize(), nearbyUserIds.size());
        
        if (start >= nearbyUserIds.size()) {
            return new PageResult<>(new ArrayList<>(), 0L, (long) request.getPageNum(), (long) request.getPageSize());
        }
        
        List<Long> pagedUserIds = nearbyUserIds.subList(start, end);
        
        // 构建响应数据
        List<AlumniLocationResponse> responseList = buildAlumniLocationResponses(
            pagedUserIds, 
            request.getLongitude().doubleValue(),
            request.getLatitude().doubleValue()
        );
        
        // 应用筛选条件
        responseList = applyFilters(responseList, request.getIndustry(), request.getCity());
        
        log.info("查询附近校友完成：总数={}, 当前页={}", nearbyUserIds.size(), responseList.size());
        
        return new PageResult<>(responseList, (long) nearbyUserIds.size(), 
            (long) request.getPageNum(), (long) request.getPageSize());
    }
    
    @Override
    public List<AlumniLocationResponse> getAlumniInBounds(BoundsQueryRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        log.info("查询可视区域内校友：userId={}, 西南({}, {}), 东北({}, {})", 
            userId, request.getSouthWestLng(), request.getSouthWestLat(),
            request.getNorthEastLng(), request.getNorthEastLat());
        
        // 从数据库查询范围内的位置
        List<LocationEntity> locations = locationDao.listByBounds(
            request.getSouthWestLng(),
            request.getSouthWestLat(),
            request.getNorthEastLng(),
            request.getNorthEastLat()
        );
        
        // 过滤掉当前用户
        locations = locations.stream()
            .filter(loc -> !loc.getUserId().equals(userId))
            .collect(Collectors.toList());
        
        // 构建响应（不计算距离）
        List<AlumniLocationResponse> responseList = locations.stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
        
        // 应用筛选条件
        responseList = applyFilters(responseList, request.getIndustry(), request.getCity());
        
        log.info("查询可视区域内校友完成：总数={}", responseList.size());
        
        return responseList;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePrivacySetting(PrivacySettingRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        log.info("更新位置隐私设置：userId={}, isVisible={}, level={}", 
            userId, request.getIsVisible(), request.getVisibilityLevel());
        
        // 查询现有位置
        LocationEntity existing = locationDao.getByUserId(userId);
        AssertUtil.notNull(existing, ResultCode.LOCATION_NOT_FOUND);
        
        // 更新隐私设置
        existing.setIsVisible(request.getIsVisible());
        if (request.getVisibilityLevel() != null) {
            existing.setVisibilityLevel(request.getVisibilityLevel());
            
            // 重新计算模糊位置
            double[] fuzzyCoords = GeoUtils.fuzzyLocation(
                existing.getLongitude().doubleValue(),
                existing.getLatitude().doubleValue(),
                request.getVisibilityLevel().getValue()
            );
            existing.setFuzzyLongitude(BigDecimal.valueOf(fuzzyCoords[0]));
            existing.setFuzzyLatitude(BigDecimal.valueOf(fuzzyCoords[1]));
        }
        
        // 保存到数据库
        boolean updated = locationDao.updateById(existing);
        AssertUtil.isTrue(updated, ResultCode.LOCATION_PRIVACY_UPDATE_ERROR);
        
        // 如果设置为不可见，从 Redis 中删除
        if (Boolean.FALSE.equals(request.getIsVisible())) {
            redisClient.geoRemove(CacheConstants.GEO_KEY, userId);
        }
        
        log.info("位置隐私设置更新成功：userId={}", userId);
    }
    
    @Override
    public AlumniLocationResponse getMyLocation() {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        // 查询位置
        LocationEntity location = locationDao.getByUserId(userId);
        if (location == null) {
            return null;
        }
        
        // 转换为响应（显示真实位置，不模糊）
        AlumniLocationResponse response = new AlumniLocationResponse();
        response.setUserId(userId);
        response.setLongitude(location.getLongitude());
        response.setLatitude(location.getLatitude());
        response.setProvince(location.getProvince());
        response.setCity(location.getCity());
        response.setDistrict(location.getDistrict());
        
        // 填充用户信息
        fillUserInfo(response, userId);
        
        return response;
    }
    
    // ================================ 私有方法 ================================
    
    /**
     * 同步位置到 Redis GEO
     */
    private void syncToRedisGeo(Long userId, double longitude, double latitude) {
        try {
            redisClient.geoAdd(CacheConstants.GEO_KEY, longitude, latitude, userId, CacheConstants.ExpireTime.LOCATION_CACHE_EXPIRE);
        } catch (Exception e) {
            log.error("同步位置到Redis失败：userId={}", userId, e);
        }
    }
    
    /**
     * 从 Redis GEO 查询附近用户
     */
    private List<Long> queryFromRedisGeo(double longitude, double latitude, int radius) {
        try {
            return redisClient.geoRadius(CacheConstants.GEO_KEY, longitude, latitude, radius);
        } catch (Exception e) {
            log.error("从Redis GEO查询失败", e);
            return new ArrayList<>();
        }
    }
    
    /**
     * 从数据库查询附近用户
     */
    private List<Long> queryFromDatabase(NearbyAlumniRequest request) {
        // 计算矩形范围
        double[][] bounds = GeoUtils.calculateBounds(
            request.getLongitude().doubleValue(),
            request.getLatitude().doubleValue(),
            request.getRadius()
        );
        
        // 查询范围内的位置
        List<LocationEntity> locations = locationDao.listByBounds(
            BigDecimal.valueOf(bounds[0][0]),
            BigDecimal.valueOf(bounds[0][1]),
            BigDecimal.valueOf(bounds[1][0]),
            BigDecimal.valueOf(bounds[1][1])
        );
        
        // 计算精确距离并过滤
        final double centerLng = request.getLongitude().doubleValue();
        final double centerLat = request.getLatitude().doubleValue();
        final int radius = request.getRadius();
        
        return locations.stream()
            .filter(loc -> {
                int distance = GeoUtils.calculateDistance(
                    centerLng, centerLat,
                    loc.getLongitude().doubleValue(),
                    loc.getLatitude().doubleValue()
                );
                return distance <= radius;
            })
            .map(LocationEntity::getUserId)
            .collect(Collectors.toList());
    }
    
    /**
     * 构建校友位置响应列表
     */
    private List<AlumniLocationResponse> buildAlumniLocationResponses(List<Long> userIds, 
                                                                       double centerLng, 
                                                                       double centerLat) {
        return userIds.stream()
            .map(uid -> {
                // 查询位置
                LocationEntity location = locationDao.getVisibleByUserId(uid);
                if (location == null) {
                    return null;
                }
                
                // 转换为响应
                AlumniLocationResponse response = convertToResponse(location);
                
                // 计算距离
                int distance = GeoUtils.calculateDistance(
                    centerLng, centerLat,
                    location.getFuzzyLongitude().doubleValue(),
                    location.getFuzzyLatitude().doubleValue()
                );
                response.setDistance(distance);
                
                return response;
            })
            .filter(java.util.Objects::nonNull)
            .collect(Collectors.toList());
    }
    
    /**
     * 转换位置实体为响应对象
     */
    private AlumniLocationResponse convertToResponse(LocationEntity location) {
        AlumniLocationResponse response = new AlumniLocationResponse();
        response.setUserId(location.getUserId());
        // 使用模糊位置
        response.setLongitude(location.getFuzzyLongitude());
        response.setLatitude(location.getFuzzyLatitude());
        response.setProvince(location.getProvince());
        response.setCity(location.getCity());
        response.setDistrict(location.getDistrict());
        
        // 填充用户信息
        fillUserInfo(response, location.getUserId());
        
        return response;
    }
    
    /**
     * 填充用户信息
     */
    private void fillUserInfo(AlumniLocationResponse response, Long userId) {
        try {
            UserEntity user = userDao.getById(userId);
            if (user != null) {
                response.setName(user.getRealName());
                response.setAvatar(user.getAvatar());
                response.setCompany(user.getCompanyName());
                response.setPosition(user.getJobTitle());
                response.setIndustry(user.getIndustry());
            }
        } catch (Exception e) {
            log.error("填充用户信息失败：userId={}", userId, e);
        }
    }
    
    /**
     * 应用筛选条件
     */
    private List<AlumniLocationResponse> applyFilters(List<AlumniLocationResponse> list, 
                                                       String industry, 
                                                       String city) {
        return list.stream()
            .filter(item -> {
                if (industry != null && !industry.isEmpty()) {
                    return industry.equals(item.getIndustry());
                }
                return true;
            })
            .filter(item -> {
                if (city != null && !city.isEmpty()) {
                    return city.equals(item.getCity());
                }
                return true;
            })
            .collect(Collectors.toList());
    }
}

