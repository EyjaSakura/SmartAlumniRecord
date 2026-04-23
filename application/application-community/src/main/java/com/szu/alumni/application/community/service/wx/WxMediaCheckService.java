package com.szu.alumni.application.community.service.wx;

import com.szu.alumni.component.wx.model.WxMediaCheckPushResult;

/**
 * 微信多媒体内容检测服务
 * 处理微信服务器推送的内容安全检测结果
 * 
 * @author SmartAlumniRecord
 */
public interface WxMediaCheckService {
    
    /**
     * 处理微信内容安全检测推送结果
     * 
     * @param pushResult 微信推送结果
     */
    void processPush(WxMediaCheckPushResult pushResult);
}
