package com.szu.alumni.component.repository.dao.card;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.card.BusinessCardEntity;

import java.util.List;

/**
 * 名片表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface BusinessCardDao extends IService<BusinessCardEntity> {
    
    /**
     * 根据用户ID查询名片列表
     * 
     * @param userId 用户ID
     * @return 名片列表
     */
    List<BusinessCardEntity> listByUserId(Long userId);
    
    /**
     * 根据用户ID查询默认名片
     * 
     * @param userId 用户ID
     * @return 名片实体
     */
    BusinessCardEntity getDefaultCardByUserId(Long userId);
    
    /**
     * 名片分享次数+1
     * 
     * @param cardId 名片ID
     * @return 是否成功
     */
    boolean increaseShareCount(Long cardId);
}

