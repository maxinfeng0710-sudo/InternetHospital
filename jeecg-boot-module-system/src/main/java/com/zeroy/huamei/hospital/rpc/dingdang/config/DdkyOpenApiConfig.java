package com.zeroy.huamei.hospital.rpc.dingdang.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 叮当快药开放平台配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "ddky.open")
public class DdkyOpenApiConfig {

    /**
     * 叮当分配的appId
     */
    private String appId;

    /**
     * 叮当分配的appSecret（用于签名）
     */
    private String appSecret;

    /**
     * 接口网关地址（统一请求地址）
     */
    private String gatewayUrl = "https://prethird.ddky.com/opm/openApi/rest";

    /**
     * 叮当分配的appId
     */
    private String shopId;

    /**
     * 接口版本号，固定1.0
     */
    private final String version = "1.0";

    /**
     * 时间戳格式，固定yyyy-MM-dd HH:mm:ss
     */
    private final String timestampPattern = "yyyy-MM-dd HH:mm:ss";
}