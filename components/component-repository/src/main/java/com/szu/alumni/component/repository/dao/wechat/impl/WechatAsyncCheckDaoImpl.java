package com.szu.alumni.component.repository.dao.wechat.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.szu.alumni.component.common.entity.wechat.WechatAsyncCheckEntity;
import com.szu.alumni.component.repository.dao.wechat.WechatAsyncCheckDao;
import com.szu.alumni.component.repository.mapper.WechatAsyncCheckMapper;
import org.springframework.stereotype.Service;

/**
 * Created by IntelliJ IDEA.
 *
 * @Author : Zys
 * @create 2026/4/23 18:17
 */
@Service
public class WechatAsyncCheckDaoImpl extends ServiceImpl<WechatAsyncCheckMapper, WechatAsyncCheckEntity> implements WechatAsyncCheckDao {
    /**
     * 根据 traceId 查询微信检测记录
     *
     * @param traceId 微信 traceId
     * @return 微信检测记录
     */
    @Override
    public WechatAsyncCheckEntity getByTraceId(String traceId) {
        return lambdaQuery()
                .eq(WechatAsyncCheckEntity::getTraceId, traceId).one();
    }
}
