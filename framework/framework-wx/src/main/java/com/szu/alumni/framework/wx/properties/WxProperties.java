package com.szu.alumni.framework.wx.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/10 23:14
 */
@Data
@Component
@ConfigurationProperties(prefix = "wx.miniapp")
public class WxProperties {
    /**
     * 小程序appid
     */
    private String appid;

    /**
     * 小程序secret
     */
    private String secret;

}
