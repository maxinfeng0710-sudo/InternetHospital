package com.zeroy.huamei.common.RegulatoryPlatform;

import com.zeroy.huamei.common.RegulatoryPlatform.properties.RegulatoryPlatformProperties;
import com.zeroy.huamei.hospital.inter.util.RegulatoryPlatformClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 监管平台客户端配置类
 */
@Configuration
public class RegulatoryPlatformConfig {

    /**
     * 注入配置实体 + 构建工具类Bean
     * 配置实体由Spring自动注入，无需额外注解
     */
    @Bean
    public RegulatoryPlatformClient regulatoryPlatformClient(
            RegulatoryPlatformProperties platformProperties) {

        return new RegulatoryPlatformClient(
                platformProperties.getAppId(),
                platformProperties.getAppSecret(),
                platformProperties.getAesEncodeKey(),
                platformProperties.getApiUrl(),
                platformProperties.getUploadUrl()
        );
    }
}
