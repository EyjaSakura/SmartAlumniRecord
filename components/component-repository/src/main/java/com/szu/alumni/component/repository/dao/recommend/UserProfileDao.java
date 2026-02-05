package com.szu.alumni.component.repository.dao.recommend;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.recommend.UserProfileEntity;

import java.util.Map;

/**
 * 用户画像数据访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface UserProfileDao extends IService<UserProfileEntity> {

    /**
     * 根据用户ID查询用户画像
     * 
     * @param userId 用户ID
     * @return 用户画像
     */
    UserProfileEntity getByUserId(Long userId);

    /**
     * 保存或更新用户画像
     * 
     * @param userId 用户ID
     * @param tagPreferences 标签偏好
     * @param postTypePreferences 帖子类型偏好
     * @return 是否成功
     */
    boolean saveOrUpdateProfile(Long userId, Map<String, Double> tagPreferences, 
                                Map<String, Double> postTypePreferences);

    /**
     * 更新用户向量key
     * 
     * @param userId 用户ID
     * @param vectorKey 向量key
     * @return 是否成功
     */
    boolean updateVectorKey(Long userId, String vectorKey);

    /**
     * 更新用户活跃信息
     * 
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean updateActiveInfo(Long userId);
}
