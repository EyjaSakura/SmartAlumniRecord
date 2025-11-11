package com.szu.alumni.framework.wx.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.szu.alumni.framework.wx.properties.WxProperties;
import com.szu.alumni.framework.wx.service.WxService;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/10 23:15
 */
@Configuration
@EnableConfigurationProperties(WxProperties.class)
public class WxAutoConfiguration {

    /**
     * 创建微信小程序服务实例
     *
     * @return WxService实例
     */
    @Bean
    public WxService wxMaService(WxProperties wxProperties) {
        return new WxService(wxProperties);
    }
}
