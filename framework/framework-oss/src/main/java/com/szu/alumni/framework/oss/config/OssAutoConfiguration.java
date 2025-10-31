package com.szu.alumni.framework.oss.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.szu.alumni.framework.oss.properties.OssProperties;
import com.szu.alumni.framework.oss.service.OssService;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OSS对象存储自动配置类
 * 自动配置OSS客户端和服务
 *
 * @author SmartAlumniRecord
 */
@Configuration
@EnableConfigurationProperties(OssProperties.class)
public class OssAutoConfiguration {

    /**
     * 创建阿里云OSS客户端
     *
     * @param ossProperties OSS配置属性
     * @return OSS客户端实例
     */
    @Bean
    public OSS ossClient(OssProperties ossProperties) {
        return new OSSClientBuilder().build(
            ossProperties.getEndpoint(),
            ossProperties.getAccessKeyId(),
            ossProperties.getAccessKeySecret()
        );
    }

    /**
     * 注册OSS服务到Spring容器
     *
     * @param ossClient OSS客户端
     * @param ossProperties OSS配置属性
     * @return OssService实例
     */
    @Bean
    public OssService ossService(OSS ossClient, OssProperties ossProperties) {
        return new OssService(ossClient, ossProperties);
    }
}

