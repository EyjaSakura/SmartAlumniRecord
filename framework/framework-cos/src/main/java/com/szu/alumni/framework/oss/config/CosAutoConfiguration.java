package com.szu.alumni.framework.oss.config;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.http.HttpProtocol;
import com.qcloud.cos.region.Region;
import com.szu.alumni.framework.oss.properties.CosProperties;
import com.szu.alumni.framework.oss.service.CosService;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Created by IntelliJ IDEA.
 * &#064;Author : Zys
 * &#064;create 2025/11/24 14:55
 */
@Configuration
@EnableConfigurationProperties(CosProperties.class)
public class CosAutoConfiguration {

    @Bean
    public COSClient cosClient(CosProperties cosProperties) {
        // 初始化用户身份信息(secretId, secretKey)
        COSCredentials cred = new BasicCOSCredentials(cosProperties.getAccessKey(), cosProperties.getSecretKey());
        // 设置bucket的区域
        ClientConfig clientConfig = new ClientConfig(new Region(cosProperties.getRegion()));
        // 设置https
        clientConfig.setHttpProtocol(HttpProtocol.https);
        // 生成cos客户端
        return new COSClient(cred, clientConfig);
    }

    @Bean
    public CosService cosService(COSClient cosClient, CosProperties cosProperties) {
        return new CosService(cosClient, cosProperties);
    }

}
