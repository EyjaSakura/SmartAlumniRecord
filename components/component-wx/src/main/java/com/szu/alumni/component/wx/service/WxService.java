package com.szu.alumni.component.wx.service;

import cn.hutool.http.HttpUtil;
import com.szu.alumni.component.wx.properties.WxProperties;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.util.JsonUtil;
import com.szu.alumni.component.wx.model.WxJscode2SessionResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 微信小程序服务类
 * 仅提供微信登录相关的基础 API 调用能力
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class WxService {
    
    private final WxProperties wxProperties;

    /**
     * 微信登录凭证校验接口地址
     */
    private static final String JS_CODE_2_SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    /**
     * 微信登录凭证校验
     * 调用微信 jscode2session 接口，获取用户的 OpenID 和 SessionKey
     *
     * @param wxMpCode 微信登录凭证（code）
     * @return 登录结果，包含 openid、session_key 等信息
     */
    public WxJscode2SessionResult jsCode2Session(String wxMpCode) {
        // 构建请求参数
        String url = JS_CODE_2_SESSION_URL +
                "?appid=" + wxProperties.getAppid() +
                "&secret=" + wxProperties.getSecret() +
                "&js_code=" + wxMpCode +
                "&grant_type=authorization_code";

        try {
            // 发送 HTTP 请求
            String response = HttpUtil.get(url);

            // 解析响应结果
            WxJscode2SessionResult result = JsonUtil.fromJson(response, WxJscode2SessionResult.class);

            // 检查是否有错误码
            if (result.getErrcode() != null && result.getErrcode() != 0) {
                log.error("微信登录凭证校验失败：errcode={}, errmsg={}", result.getErrcode(), result.getErrmsg());
                throw new BusinessException("微信登录失败：" + result.getErrmsg());
            }

            log.info("微信登录成功：openid={}", result.getOpenid());
            return result;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("微信登录凭证校验异常：{}", e.getMessage(), e);
            throw new BusinessException("微信登录凭证校验异常：" + e.getMessage());
        }
    }
}
