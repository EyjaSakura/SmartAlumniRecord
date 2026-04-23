package com.szu.alumni.component.wx.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 微信小程序配置属性
 *
 * @author SmartAlumniRecord
 */
@Data
@Component
@ConfigurationProperties(prefix = "wx.miniapp")
public class WxProperties {
    
    /**
     * 小程序 appid
     */
    private String appid;

    /**
     * 小程序 secret
     */
    private String secret;
    
    /**
     * 消息推送 Token（用于验证签名）
     */
    private String token;
    
    /**
     * 消息推送 EncodingAESKey（用于消息加解密）
     */
    private String encodingAesKey;
}
