package com.zeroy.huamei.common.RegulatoryPlatform.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 监管平台配置参数绑定实体
 * prefix 对应配置文件中的参数前缀
 */
@Data
@Component
@ConfigurationProperties(prefix = "regulatory.platform")
public class RegulatoryPlatformProperties {

    // 接口核心参数（与配置文件key一一对应）
    private String appId;
    private String appSecret;
    private String aesEncodeKey;
    private String apiUrl;
    private String uploadUrl;

    // HTTP超时参数（可选扩展）
    private Integer httpConnectTimeout = 5000; // 默认值
    private Integer httpReadTimeout = 10000;
}