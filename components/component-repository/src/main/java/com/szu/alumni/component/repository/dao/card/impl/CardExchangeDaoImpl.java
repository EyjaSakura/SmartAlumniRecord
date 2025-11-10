package com.szu.alumni.component.repository.dao.card.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.card.CardExchangeEntity;
import com.szu.alumni.component.repository.dao.card.CardExchangeDao;
import com.szu.alumni.component.repository.mapper.CardExchangeMapper;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 名片交换记录表的数据库访问实现类
 * 
 * @author SmartAlumniRecord
 */
@Service
public class CardExchangeDaoImpl extends ServiceImpl<CardExchangeMapper, CardExchangeEntity> implements CardExchangeDao {
    
    @Override
    public List<CardExchangeEntity> listBySenderId(Long senderId) {
        // 根据发送方ID查询交换记录列表，按创建时间倒序
        return lambdaQuery()
                .eq(CardExchangeEntity::getSenderId, senderId)
                .orderByDesc(CardExchangeEntity::getCreateTime)
                .list();
    }
    
    @Override
    public List<CardExchangeEntity> listByReceiverId(Long receiverId) {
        // 根据接收方ID查询交换记录列表，按创建时间倒序
        return lambdaQuery()
                .eq(CardExchangeEntity::getReceiverId, receiverId)
                .orderByDesc(CardExchangeEntity::getCreateTime)
                .list();
    }
    
    @Override
    public List<CardExchangeEntity> listByReceiverIdAndStatus(Long receiverId, Integer status) {
        // 根据接收方ID和状态查询交换记录列表
        return lambdaQuery()
                .eq(CardExchangeEntity::getReceiverId, receiverId)
                .eq(CardExchangeEntity::getStatus, status)
                .orderByDesc(CardExchangeEntity::getCreateTime)
                .list();
    }
}

