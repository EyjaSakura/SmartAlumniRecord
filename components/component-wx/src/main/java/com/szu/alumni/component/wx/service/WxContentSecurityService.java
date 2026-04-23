package com.szu.alumni.component.wx.service;

import cn.hutool.http.HttpUtil;
import com.szu.alumni.component.wx.model.*;
import com.szu.alumni.component.wx.properties.WxProperties;
import com.szu.alumni.framework.base.exception.BusinessException;
import com.szu.alumni.framework.base.util.JsonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 微信内容安全服务
 * 提供文本、多媒体内容安全检测的 API 调用能力
 *
 * @author SmartAlumniRecord
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WxContentSecurityService {

    private final WxProperties wxProperties;

    private final WxAccessTokenService wxAccessTokenService;

    /**
     * 文本内容安全检测接口地址
     */
    private static final String MSG_SEC_CHECK_URL = "https://api.weixin.qq.com/wxa/msg_sec_check";

    /**
     * 多媒体内容安全检测接口地址
     */
    private static final String MEDIA_CHECK_ASYNC_URL = "https://api.weixin.qq.com/wxa/media_check_async";

    // ==================== 文本内容安全检测（同步） ====================

    /**
     * 文本内容安全检测 2.0 版本（同步）
     * 检测文本内容是否含有违法违规内容
     *
     * @param content 待检测的文本内容（最大 2500 字符）
     * @param scene 场景枚举值：1=资料，2=评论，3=论坛，4=社交日志
     * @param openid 用户的 openid（用户需在近两小时访问过小程序）
     * @return 检测结果：0=违规，1=正常，2=疑似违规
     */
    public Integer checkTextSecurity(String content, Integer scene, String openid) {
        // 获取 access_token
        String accessToken = getAccessToken();

        // 构建请求体
        WxMsgSecCheckRequest request = new WxMsgSecCheckRequest();
        request.setContent(content);
        request.setScene(scene);
        request.setOpenid(openid);
        request.setVersion("2");

        String url = MSG_SEC_CHECK_URL + "?access_token=" + accessToken;

        try {
            // 发送 POST 请求
            String response = HttpUtil.post(url, JsonUtil.toJson(request));
            
            // 记录响应
            log.debug("文本检测响应：{}", response);

            // 解析响应结果
            WxMsgSecCheckResponse responseResult = JsonUtil.fromJson(response, WxMsgSecCheckResponse.class);
            
            // 检查解析结果
            if (responseResult == null) {
                log.error("文本检测响应解析失败，原始响应：{}", response);
                throw new BusinessException("文本检测响应解析失败");
            }

            // 检查错误码
            if (responseResult.getErrcode() != null && responseResult.getErrcode() != 0) {
                log.error("文本检测失败：errcode={}, errmsg={}", responseResult.getErrcode(), responseResult.getErrmsg());
                throw new BusinessException("文本内容检测失败：" + responseResult.getErrmsg());
            }

            // 从 result 对象中获取综合结果
            WxMsgSecCheckResponse.Result resultObj = responseResult.getResult();
            if (resultObj == null) {
                log.error("文本检测结果为空，完整响应：{}", responseResult);
                throw new BusinessException("文本检测结果为空");
            }

            // 将 suggest 转换为数字结果
            Integer checkResult = convertSuggestToResult(resultObj.getSuggest());
            
            log.info("文本检测结果：content={}, suggest={}, label={}, traceId={}", 
                    content,
                    resultObj.getSuggest(), 
                    resultObj.getLabel(),
                    responseResult.getTraceId());
            
            return checkResult;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("文本内容安全检测异常：{}", e.getMessage(), e);
            throw new BusinessException("文本内容安全检测异常：" + e.getMessage());
        }
    }

    /**
     * 将 suggest 转换为数字结果
     *
     * @param suggest 建议值：pass, risky, review
     * @return 0=违规，1=正常，2=疑似违规
     */
    private Integer convertSuggestToResult(String suggest) {
        if (suggest == null) {
            return 2; // 默认为疑似违规
        }
        
        switch (suggest) {
            case "pass":
                return 1;  // 正常
            case "risky":
                return 0;  // 违规
            case "review":
                return 2;  // 疑似违规
            default:
                log.warn("未知的 suggest 值：{}", suggest);
                return 2;  // 默认为疑似违规
        }
    }

    /**
     * 文本内容安全检测（简化版，默认使用评论场景）
     *
     * @param content 待检测的文本内容
     * @param openid 用户的 openid
     * @return 检测结果：0=违规，1=正常，2=疑似违规
     */
    public Integer checkTextSecurity(String content, String openid) {
        return checkTextSecurity(content, 2, openid);  // 默认使用评论场景（scene=2）
    }

    // ==================== 多媒体内容安全检测（异步） ====================

    /**
     * 多媒体内容异步校验 2.0 版本（支持图片、音频）
     * 异步检测图片或音频内容是否含有违法违规内容
     * 接口文档：https://developers.weixin.qq.com/miniprogram/dev/server/API/sec-center/sec-check/api_mediacheckasync.html
     *
     * @param mediaUrl 媒体文件的 URL，支持：
     *                 - 图片：jpg, jpeg, png, bmp, gif（取首帧）
     *                 - 音频：mp3, aac, ac3, wma, flac, vorbis, opus, wav
     * @param mediaType 媒体类型：1=音频，2=图片
     * @param scene 场景枚举值：1=资料，2=评论，3=论坛，4=社交日志
     * @param openid 用户的 openid（用户需在近两小时访问过小程序）
     * @return trace_id 唯一请求标识，用于匹配异步推送结果
     */
    public String checkMediaSecurityAsync(String mediaUrl, Integer mediaType, Integer scene, String openid) {
        // 获取 access_token
        String accessToken = getAccessToken();

        // 构建请求体
        WxMediaCheckAsyncRequest request = new WxMediaCheckAsyncRequest();
        request.setMediaUrl(mediaUrl);
        request.setMediaType(mediaType);
        request.setScene(scene);
        request.setOpenid(openid);
        // version 默认值为 2

        String url = MEDIA_CHECK_ASYNC_URL + "?access_token=" + accessToken;

        try {
            // 发送 POST 请求
            String response = HttpUtil.post(url, JsonUtil.toJson(request));

            // 解析响应结果
            WxMediaCheckAsyncResponse responseResult = JsonUtil.fromJson(response, WxMediaCheckAsyncResponse.class);

            // 检查错误码
            if (responseResult.getErrcode() != null && responseResult.getErrcode() != 0) {
                String errmsg = responseResult.getErrmsg();
                log.error("媒体异步检测失败：errcode={}, errmsg={}", responseResult.getErrcode(), errmsg);
                throw new BusinessException("媒体内容检测失败：" + errmsg);
            }

            // 返回 trace_id
            String traceId = responseResult.getTraceId();
            log.info("媒体异步检测任务提交成功：traceId={}, mediaUrl={}", traceId, mediaUrl);
            return traceId;

        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("媒体内容异步检测异常：{}", e.getMessage(), e);
            throw new BusinessException("媒体内容异步检测异常：" + e.getMessage());
        }
    }

    /**
     * 处理微信内容安全异步检测结果推送
     * 接收微信服务器推送的异步检测结果并处理
     * 接口文档：https://developers.weixin.qq.com/miniprogram/dev/server/API/sec-center/sec-check/api_mediacheckasync.html
     *
     * @param pushResult 微信推送的检测结果
     * @return 处理建议：PASS=通过，REJECT=拒绝，REVIEW=人工审核
     */
    public String processMediaCheckPush(WxMediaCheckPushResult pushResult) {
        try {
            log.info("收到微信内容安全检测结果推送：traceId={}, appid={}", 
                    pushResult.getTraceId(), pushResult.getAppid());

            // 检查错误码，仅当 errcode 为 0 时结果有效
            if (pushResult.getErrcode() != null && pushResult.getErrcode() != 0) {
                // -1008 表示下载媒体文件失败
                if (pushResult.getErrcode() == -1008) {
                    log.error("下载媒体文件失败，请检查 media_url 是否有效，traceId={}", pushResult.getTraceId());
                } else {
                    log.error("检测结果错误：errcode={}, traceId={}", pushResult.getErrcode(), pushResult.getTraceId());
                }
                return "REJECT";
            }

            // 获取检测结果
            WxMediaCheckResult result = pushResult.getResult();
            if (result == null) {
                log.error("检测结果为空，traceId={}", pushResult.getTraceId());
                return "REJECT";
            }

            String suggest = result.getSuggest();
            Integer label = result.getLabel();

            log.info("检测结果：suggest={}, label={}, traceId={}", suggest, label, pushResult.getTraceId());

            // 根据建议处理
            if ("pass".equals(suggest)) {
                // 通过
                log.info("内容检测通过：traceId={}", pushResult.getTraceId());
                return "PASS";
            } else if ("risky".equals(suggest)) {
                // 违规，拒绝
                log.warn("内容违规，拒绝：traceId={}, label={}", pushResult.getTraceId(), label);
                return "REJECT";
            } else if ("review".equals(suggest)) {
                // 疑似违规，人工审核
                log.warn("内容疑似违规，需要人工审核：traceId={}, label={}", pushResult.getTraceId(), label);
                return "REVIEW";
            } else {
                log.error("未知的检测建议：suggest={}, traceId={}", suggest, pushResult.getTraceId());
                return "REJECT";
            }

        } catch (Exception e) {
            log.error("处理微信内容安全检测结果推送异常：{}", e.getMessage(), e);
            throw new BusinessException("处理检测结果推送异常：" + e.getMessage());
        }
    }

    /**
     * 获取检测结果标签的文字说明
     *
     * @param label 标签 ID
     * @return 标签说明
     */
    public String getLabelDescription(Integer label) {
        if (label == null) {
            return "未知标签";
        }
        
        switch (label) {
            case 100:
                return "正常";
            case 20001:
                return "时政";
            case 20002:
                return "色情";
            case 20006:
                return "违法犯罪";
            case 21000:
                return "其他";
            default:
                return "未知标签：" + label;
        }
    }

    // ==================== 辅助方法 ====================

    /**
     * 获取微信 access_token
     * 使用 WxAccessTokenService 提供的缓存机制
     *
     * @return access_token
     */
    private String getAccessToken() {
        return wxAccessTokenService.getAccessToken();
    }
}
