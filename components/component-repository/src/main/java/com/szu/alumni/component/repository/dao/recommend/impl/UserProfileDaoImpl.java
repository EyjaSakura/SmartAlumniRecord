package com.szu.alumni.component.repository.dao.recommend.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.recommend.UserProfileEntity;
import com.szu.alumni.component.repository.dao.recommend.UserProfileDao;
import com.szu.alumni.component.repository.mapper.UserProfileMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 用户画像数据访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class UserProfileDaoImpl extends ServiceImpl<UserProfileMapper, UserProfileEntity> implements UserProfileDao {

    @Override
    public UserProfileEntity getByUserId(Long userId) {
        // 根据用户ID查询用户画像
        return lambdaQuery()
                .eq(UserProfileEntity::getUserId, userId)
                .one();
    }

    @Override
    public boolean saveOrUpdateProfile(Long userId, Map<String, Double> tagPreferences, 
                                      Map<String, Double> postTypePreferences) {
        // 查询是否存在
        UserProfileEntity existing = getByUserId(userId);
        
        if (existing != null) {
            // 更新现有画像
            return lambdaUpdate()
                    .eq(UserProfileEntity::getUserId, userId)
                    .set(UserProfileEntity::getTagPreferences, tagPreferences)
                    .set(UserProfileEntity::getPostTypePreferences, postTypePreferences)
                    .set(UserProfileEntity::getLastActiveTime, LocalDateTime.now())
                    .update();
        } else {
            // 创建新画像
            UserProfileEntity profile = UserProfileEntity.builder()
                    .userId(userId)
                    .tagPreferences(tagPreferences)
                    .postTypePreferences(postTypePreferences)
                    .activeDays(1)
                    .lastActiveTime(LocalDateTime.now())
                    .build();
            return save(profile);
        }
    }

    @Override
    public boolean updateVectorKey(Long userId, String vectorKey) {
        // 更新用户向量key
        return lambdaUpdate()
                .eq(UserProfileEntity::getUserId, userId)
                .set(UserProfileEntity::getInterestVectorKey, vectorKey)
                .update();
    }

    @Override
    public boolean updateActiveInfo(Long userId) {
        // 更新用户活跃信息
        return lambdaUpdate()
                .eq(UserProfileEntity::getUserId, userId)
                .setSql("active_days = active_days + 1")
                .set(UserProfileEntity::getLastActiveTime, LocalDateTime.now())
                .update();
    }
}
