package com.szu.alumni.component.wx.config;

import com.szu.alumni.component.wx.properties.WxProperties;
import com.szu.alumni.component.wx.service.WxService;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 微信小程序组件自动配置
 *
 * @author SmartAlumniRecord
 */
@Configuration
@EnableConfigurationProperties(WxProperties.class)
public class WxAutoConfiguration {
}
