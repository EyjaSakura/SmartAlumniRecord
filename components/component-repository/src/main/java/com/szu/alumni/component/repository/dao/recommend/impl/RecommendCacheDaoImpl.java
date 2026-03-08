package com.szu.alumni.component.repository.dao.recommend.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.recommend.RecommendCacheEntity;
import com.szu.alumni.component.repository.dao.recommend.RecommendCacheDao;
import com.szu.alumni.component.repository.mapper.RecommendCacheMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 推荐缓存数据访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class RecommendCacheDaoImpl extends ServiceImpl<RecommendCacheMapper, RecommendCacheEntity> implements RecommendCacheDao {

    @Override
    public RecommendCacheEntity getByUserIdAndType(Long userId, String recommendType) {
        // 获取用户的推荐缓存
        return lambdaQuery()
                .eq(RecommendCacheEntity::getUserId, userId)
                .eq(RecommendCacheEntity::getRecommendType, recommendType)
                .one();
    }

    @Override
    public boolean saveCache(Long userId, String recommendType, List<Long> itemIds, int expireMinutes) {
        // 计算过期时间
        LocalDateTime expireTime = LocalDateTime.now().plusMinutes(expireMinutes);
        
        // 查询是否存在
        RecommendCacheEntity existing = getByUserIdAndType(userId, recommendType);
        
        if (existing != null) {
            // 更新缓存
            return lambdaUpdate()
                    .eq(RecommendCacheEntity::getUserId, userId)
                    .eq(RecommendCacheEntity::getRecommendType, recommendType)
                    .set(RecommendCacheEntity::getItemIds, itemIds)
                    .set(RecommendCacheEntity::getExpireTime, expireTime)
                    .update();
        } else {
            // 创建新缓存
            RecommendCacheEntity cache = RecommendCacheEntity.builder()
                    .userId(userId)
                    .recommendType(recommendType)
                    .itemIds(itemIds)
                    .expireTime(expireTime)
                    .build();
            return save(cache);
        }
    }

    @Override
    public boolean deleteByUserIdAndType(Long userId, String recommendType) {
        // 删除用户的推荐缓存
        return lambdaUpdate()
                .eq(RecommendCacheEntity::getUserId, userId)
                .eq(RecommendCacheEntity::getRecommendType, recommendType)
                .remove();
    }

    @Override
    public int deleteExpiredCache() {
        // 删除过期的推荐缓存
        return lambdaUpdate()
                .lt(RecommendCacheEntity::getExpireTime, LocalDateTime.now())
                .remove() ? 1 : 0;
    }
}
