package com.szu.alumni.framework.wx.service;

import cn.hutool.http.HttpUtil;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.szu.alumni.framework.wx.model.WxJscode2SessionResult;
import com.szu.alumni.framework.wx.properties.WxProperties;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/10 23:26
 */

@Slf4j
@RequiredArgsConstructor
public class WxService {
    private final WxProperties wxProperties;

    /**
     * 微信登录凭证校验接口地址
     */
    private static final String JS_CODE_2_SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    public void test(){
        log.info(wxProperties.getAppid());
    }

    public WxJscode2SessionResult jsCode2Session(String wxMpCode) {

        // 构建请求参数
        String url = JS_CODE_2_SESSION_URL +
                "?appid=" + wxProperties.getAppid() +
                "&secret=" + wxProperties.getSecret() +
                "&js_code=" + wxMpCode +
                "&grant_type=authorization_code";

        try {
            // 发送HTTP请求
            String response = HttpUtil.get(url);

            // 解析响应结果
            WxJscode2SessionResult result = JsonUtil.fromJson(response, WxJscode2SessionResult.class);

            // 检查是否有错误码
            if (result.getErrcode() != null && result.getErrcode() != 0) {
                log.error("微信登录凭证校验失败: errcode={}, errmsg={}", result.getErrcode(), result.getErrmsg());
                throw new BusinessException("微信登录凭证校验失败: " + result.getErrmsg());
            }

            return result;
        } catch (Exception e) {
            log.error("微信登录凭证校验异常: {}", e.getMessage(), e);
            throw new BusinessException("微信登录凭证校验异常");
        }
    }
}
