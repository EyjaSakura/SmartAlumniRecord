package com.szu.alumni.application.community.service.location.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.szu.alumni.application.community.service.location.LocationService;
import com.szu.alumni.component.cache.constant.CacheConstants;
import com.szu.alumni.component.cache.utils.RedisClient;
import com.szu.alumni.component.common.dto.location.request.LocationUpdateRequest;
import com.szu.alumni.component.common.dto.location.request.NearbyAlumniRequest;
import com.szu.alumni.component.common.dto.location.request.PrivacySettingRequest;
import com.szu.alumni.component.common.dto.location.response.AlumniLocationResponse;
import com.szu.alumni.component.common.dto.page.PageResult;
import com.szu.alumni.component.common.entity.location.LocationEntity;
import com.szu.alumni.component.common.entity.user.UserEntity;
import com.szu.alumni.component.common.enums.VisibilityLevelEnum;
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
        AssertUtil.isNull(existing, ResultCode.LOCATION_ALREADY_EXISTS);

        // 验证坐标有效性
        boolean validCoordinate = GeoUtils.isValidCoordinate(request.getLongitude().doubleValue(), request.getLatitude().doubleValue());
        AssertUtil.isTrue(validCoordinate, ResultCode.LOCATION_COORDINATE_INVALID);

        // 记录日志
        log.info("添加用户位置：userId={}, lng={}, lat={}, city={}", 
            userId, request.getLongitude(), request.getLatitude(), request.getCity());
        
        // 构建位置实体
        LocationEntity entity = BeanUtil.copyProperties(request, LocationEntity.class);
        entity.setUserId(userId);

        // 计算模糊位置
        setFuzzyLocation(entity, request.getLongitude(), request.getLatitude(), request.getVisibilityLevel());
        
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
        boolean validCoordinate = GeoUtils.isValidCoordinate(request.getLongitude().doubleValue(), request.getLatitude().doubleValue());
        AssertUtil.isTrue(validCoordinate, ResultCode.LOCATION_COORDINATE_INVALID);

        // 记录日志
        log.info("更新用户位置：userId={}, lng={}, lat={}, city={}", 
            userId, request.getLongitude(), request.getLatitude(), request.getCity());
        
        // 构建位置实体（保留原有ID）
        LocationEntity entity = BeanUtil.copyProperties(request, LocationEntity.class);
        entity.setId(existing.getId());
        entity.setUserId(userId);

        // 计算模糊位置
        setFuzzyLocation(entity, request.getLongitude(), request.getLatitude(), request.getVisibilityLevel());
        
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
        
        // 优先从 Redis GEO 查询
        List<Long> nearbyUserIds = redisClient.geoRadius(
                CacheConstants.GEO_KEY,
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
        
        // 如果起始位置超出范围，返回空结果
        if (start >= nearbyUserIds.size()) {
            return new PageResult<>(List.of(), (long) nearbyUserIds.size(), 
                (long) request.getPageNum(), (long) request.getPageSize());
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
    @Transactional(rollbackFor = Exception.class)
    public void updatePrivacySetting(PrivacySettingRequest request) {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);
        
        log.info("更新位置隐私设置：userId={}, isVisible={}, level={}", 
            userId, request.getIsVisible(), request.getVisibilityLevel());
        
        // 查询现有位置
        LocationEntity location = locationDao.getByUserId(userId);
        AssertUtil.notNull(location, ResultCode.LOCATION_NOT_FOUND);
        
        // 更新隐私设置
        location.setIsVisible(request.getIsVisible())
            .setVisibilityLevel(request.getVisibilityLevel());

        // 如果隐私级别发生变化，重新计算模糊位置
        if (!location.getVisibilityLevel().equals(request.getVisibilityLevel())) {
            // 重新计算模糊位置
            setFuzzyLocation(location, location.getLongitude(), location.getLatitude(), request.getVisibilityLevel());
        }

        // 保存到数据库
        boolean updated = locationDao.updateById(location);
        AssertUtil.isTrue(updated, ResultCode.LOCATION_PRIVACY_UPDATE_ERROR);

        // 可见性调整redis
        if (!request.getIsVisible()) {
            // 删除Redis
            redisClient.geoRemove(CacheConstants.GEO_KEY, userId);
        } else {
            // 同步到 Redis GEO
            syncToRedisGeo(userId, location.getLongitude().doubleValue(), location.getLatitude().doubleValue());
        }

        log.info("位置隐私设置更新成功：userId={}", userId);
    }
    
    @Override
    public AlumniLocationResponse getMyLocation() {
        // 获取当前用户ID
        Long userId = UserContextHolder.getUserId();
        AssertUtil.notNull(userId, ResultCode.NO_LOGIN);

        // 获取用户信息
        UserEntity user = userDao.getById(userId);
        AssertUtil.notNull(user, ResultCode.USER_NOT_FOUND);
        
        // 查询位置
        LocationEntity location = locationDao.getByUserId(userId);
        AssertUtil.notNull(location, ResultCode.LOCATION_NOT_FOUND);
        return convertToResponse(location, user);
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
     * @param userIds 用户ID列表
     * @param centerLng 中心经度
     * @param centerLat 中心纬度
     */
    private List<AlumniLocationResponse> buildAlumniLocationResponses(List<Long> userIds, double centerLng, double centerLat) {
        // 查询位置集合
        List<LocationEntity> locationEntitieList = locationDao.listByUserIds(userIds);
        // 查询用户集合
        List<UserEntity> userEntities = userDao.listByIds(userIds);
        // 构建响应
        return locationEntitieList.stream()
            .map(location -> {
                // 查询用户
                UserEntity userEntity = userEntities.stream()
                        .filter(user -> user.getId().equals(location.getUserId()))
                        .findFirst()
                        .orElse(new UserEntity());
                // 构建响应
                AlumniLocationResponse alumniLocationResponse = convertToResponse(location, userEntity);
                // 计算距离
                int distance = GeoUtils.calculateDistance(
                        centerLng, centerLat,
                        location.getFuzzyLongitude().doubleValue(),
                        location.getFuzzyLatitude().doubleValue()
                );
                return alumniLocationResponse.setDistance(distance);
            })
            .toList();
    }
    
    /**
     * 转换位置实体为响应对象
     */
    private AlumniLocationResponse convertToResponse(LocationEntity location, UserEntity user) {
        // 转换为响应对象
        AlumniLocationResponse response = BeanUtil.copyProperties(location, AlumniLocationResponse.class);

        // 设置用户信息并返回
        return response.setName(user.getRealName())
                .setAvatar(user.getAvatar())
                .setCompany(user.getCompanyName())
                .setPosition(user.getJobTitle())
                .setIndustry(user.getIndustry());
    }

    /**
     * 应用筛选条件
     * @param list 位置列表
     * @param industry 行业筛选条件
     * @param city 城市筛选条件
     */
    private List<AlumniLocationResponse> applyFilters(List<AlumniLocationResponse> list, String industry, String city) {
        return list.stream()
            .filter(item ->
                    !StringUtils.isNotBlank(industry) || industry.equals(item.getIndustry()))
            .filter(item ->
                    !StringUtils.isNotBlank(city) || city.equals(item.getCity()))
            .toList();
    }

    /**
     * 设置模糊位置
     * @param entity 位置实体
     * @param longitude 经度
     * @param latitude 纬度
     * @param visibilityLevel 模糊位置等级
     */
    private void setFuzzyLocation(LocationEntity entity, BigDecimal longitude, BigDecimal latitude, VisibilityLevelEnum visibilityLevel) {
        // 计算模糊位置
        double[] fuzzyCoords = GeoUtils.fuzzyLocation(
                longitude.doubleValue(),
                latitude.doubleValue(),
                visibilityLevel
        );
        entity.setFuzzyLongitude(BigDecimal.valueOf(fuzzyCoords[0]))
            .setFuzzyLatitude(BigDecimal.valueOf(fuzzyCoords[1]));
    }
}

