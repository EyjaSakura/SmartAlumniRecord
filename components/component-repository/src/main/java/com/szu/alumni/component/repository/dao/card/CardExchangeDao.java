package com.szu.alumni.component.repository.dao.card;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.card.CardExchangeEntity;

import java.util.List;

/**
 * 名片交换记录表的数据库访问接口
 * 
 * @author SmartAlumniRecord
 */
public interface CardExchangeDao extends IService<CardExchangeEntity> {
    
    /**
     * 根据发送方ID查询交换记录列表
     * 
     * @param senderId 发送方ID
     * @return 交换记录列表
     */
    List<CardExchangeEntity> listBySenderId(Long senderId);
    
    /**
     * 根据接收方ID查询交换记录列表
     * 
     * @param receiverId 接收方ID
     * @return 交换记录列表
     */
    List<CardExchangeEntity> listByReceiverId(Long receiverId);
    
    /**
     * 根据接收方ID和状态查询交换记录列表
     * 
     * @param receiverId 接收方ID
     * @param status 状态
     * @return 交换记录列表
     */
    List<CardExchangeEntity> listByReceiverIdAndStatus(Long receiverId, Integer status);
}

