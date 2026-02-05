package com.szu.alumni.component.repository.dao.recommend;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.recommend.RecommendCacheEntity;

import java.util.List;

/**
 * 推荐缓存数据访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface RecommendCacheDao extends IService<RecommendCacheEntity> {

    /**
     * 获取用户的推荐缓存
     * 
     * @param userId 用户ID
     * @param recommendType 推荐类型
     * @return 推荐缓存
     */
    RecommendCacheEntity getByUserIdAndType(Long userId, String recommendType);

    /**
     * 保存推荐缓存
     * 
     * @param userId 用户ID
     * @param recommendType 推荐类型
     * @param itemIds 推荐项ID列表
     * @param expireMinutes 过期时间（分钟）
     * @return 是否成功
     */
    boolean saveCache(Long userId, String recommendType, List<Long> itemIds, int expireMinutes);

    /**
     * 删除用户的推荐缓存
     * 
     * @param userId 用户ID
     * @param recommendType 推荐类型
     * @return 是否成功
     */
    boolean deleteByUserIdAndType(Long userId, String recommendType);

    /**
     * 删除过期的推荐缓存
     * 
     * @return 删除数量
     */
    int deleteExpiredCache();
}
