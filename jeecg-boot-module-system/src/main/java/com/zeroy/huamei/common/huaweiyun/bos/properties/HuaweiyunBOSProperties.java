package com.zeroy.huamei.common.huaweiyun.bos.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author MXF
 * @Email **********@**
 * @since 2023/7/19
 */
@Data
@Component
@ConfigurationProperties(prefix = "huaweiyunbos.bos")
public class HuaweiyunBOSProperties {
    private String AccessKeyId;
    private String SecretAccessKey;
    private String endpoint;
    private String bucketName;

}
