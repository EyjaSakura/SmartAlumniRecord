package com.szu.alumni.application.community.controller.wx;

import com.szu.alumni.application.community.service.wx.WxMediaCheckService;
import com.szu.alumni.component.wx.model.WxMediaCheckPushResult;
import com.szu.alumni.component.wx.properties.WxProperties;
import com.szu.alumni.framework.base.response.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.security.MessageDigest;
import java.util.Arrays;

/**
 * 微信内容安全回调控制器
 * 接收微信服务器推送的多媒体内容安全检测结果
 * 
 * 文档：https://developers.weixin.qq.com/miniprogram/dev/server/API/sec-center/sec-check/api_mediacheckasync.html
 * 
 * @author SmartAlumniRecord
 */
@Slf4j
@RestController
@RequestMapping("/community/wx-callback")
@RequiredArgsConstructor
@Tag(name = "微信回调管理", description = "接收微信服务器推送的回调消息")
public class WxMediaCheckCallbackController {
    
    private final WxMediaCheckService wxMediaCheckService;
    
    private final WxProperties wxProperties;
    
    /**
     * 微信服务器验证接口（GET 请求）
     * 用于微信服务器对开发者服务器发起验证
     * 
     * 验证流程：
     * 1. 微信服务器发送 GET 请求到填写的服务器地址 URL
     * 2. 携带参数：signature、timestamp、nonce、echostr
     * 3. 开发者校验 signature 是否正确
     * 4. 校验通过后，原样返回 echostr
     * 
     * @param signature 签名
     * @param timestamp 时间戳
     * @param nonce 随机数
     * @param echostr 随机字符串
     * @return 验证结果
     */
    @GetMapping
    @Operation(summary = "微信服务器验证", description = "接收微信服务器的验证请求")
    public String verifyWxServer(
            @RequestParam("signature") String signature,
            @RequestParam("timestamp") String timestamp,
            @RequestParam("nonce") String nonce,
            @RequestParam("echostr") String echostr) {
        
        log.info("收到微信服务器验证请求：signature={}, timestamp={}, nonce={}, echostr={}", 
                signature, timestamp, nonce, echostr);
        
        // 校验签名
        boolean valid = checkSignature(signature, timestamp, nonce);
        
        if (valid) {
            log.info("微信服务器验证通过");
            return echostr;
        } else {
            log.error("微信服务器验证失败");
            return "error";
        }
    }
    
    /**
     * 校验签名
     * 
     * @param signature 微信服务器传入的签名
     * @param timestamp 时间戳
     * @param nonce 随机数
     * @return 校验结果
     */
    private boolean checkSignature(String signature, String timestamp, String nonce) {
        // 1. 将 Token、timestamp、nonce 三个参数进行字典序排序
        String[] arr = new String[] { wxProperties.getToken(), timestamp, nonce };
        Arrays.sort(arr);
        
        // 2. 将三个参数字符串拼接成一个字符串
        StringBuilder content = new StringBuilder();
        for (String s : arr) {
            content.append(s);
        }
        
        // 3. 进行 sha1 计算签名
        String encoded = sha1(content.toString());
        
        // 4. 校验签名是否正确
        return encoded.equalsIgnoreCase(signature);
    }
    
    /**
     * SHA1 加密
     * 
     * @param str 待加密字符串
     * @return 加密后的字符串
     */
    private String sha1(String str) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            byte[] bytes = digest.digest(str.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                String hex = Integer.toHexString(b & 0xff);
                if (hex.length() == 1) {
                    sb.append('0');
                }
                sb.append(hex);
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("SHA1 加密失败", e);
            throw new RuntimeException("SHA1 加密失败", e);
        }
    }
    
    /**
     * 接收微信服务器推送的多媒体内容安全检测结果（POST 请求）
     * 
     * @param request HTTP 请求
     * @param pushResult 推送结果
     * @return 处理结果
     */
    @PostMapping
    @Operation(summary = "接收微信内容安全检测推送", description = "接收微信服务器推送的多媒体内容安全检测结果")
    public Result receiveMediaCheckPush(HttpServletRequest request, 
                                        @RequestBody(required = false) WxMediaCheckPushResult pushResult) {
        log.info("收到微信服务器推送：{}", request.getRequestURI());
        
        // TODO: 实现具体的推送处理逻辑
        // 调用服务层处理推送结果
        // wxMediaCheckService.processPush(pushResult);
        
        return Result.success("success");
    }
}
