package com.szu.alumni.component.repository.dao.wechat;

import com.baomidou.mybatisplus.extension.service.IService;
import com.szu.alumni.component.common.entity.wechat.WechatAsyncCheckEntity;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/4/23 18:17
 */
public interface WechatAsyncCheckDao extends IService<WechatAsyncCheckEntity> {
    
    /**
     * 根据 traceId 查询微信检测记录
     * @param traceId 微信 traceId
     * @return 微信检测记录
     */
    WechatAsyncCheckEntity getByTraceId(String traceId);
}
