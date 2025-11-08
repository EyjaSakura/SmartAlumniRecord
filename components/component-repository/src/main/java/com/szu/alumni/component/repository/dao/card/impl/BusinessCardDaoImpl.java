package com.szu.alumni.component.repository.dao.card.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.card.BusinessCardEntity;
import com.szu.alumni.component.repository.dao.card.BusinessCardDao;
import com.szu.alumni.component.repository.mapper.BusinessCardMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 名片表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class BusinessCardDaoImpl extends ServiceImpl<BusinessCardMapper, BusinessCardEntity> implements BusinessCardDao {
    
    @Override
    public List<BusinessCardEntity> listByUserId(Long userId) {
        // 根据用户ID查询名片列表，默认名片在前
        return lambdaQuery()
                .eq(BusinessCardEntity::getUserId, userId)
                .orderByDesc(BusinessCardEntity::getIsDefault)
                .orderByDesc(BusinessCardEntity::getCreateTime)
                .list();
    }
    
    @Override
    public BusinessCardEntity getDefaultCardByUserId(Long userId) {
        // 根据用户ID查询默认名片
        return lambdaQuery()
                .eq(BusinessCardEntity::getUserId, userId)
                .eq(BusinessCardEntity::getIsDefault, 1)
                .one();
    }
    
    @Override
    public boolean increaseShareCount(Long cardId) {
        // 名片分享次数+1
        return lambdaUpdate()
                .eq(BusinessCardEntity::getId, cardId)
                .setSql("share_count = share_count + 1")
                .update();
    }
}

