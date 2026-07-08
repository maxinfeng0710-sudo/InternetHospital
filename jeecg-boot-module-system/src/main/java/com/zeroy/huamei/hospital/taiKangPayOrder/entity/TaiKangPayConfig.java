package com.zeroy.huamei.hospital.taiKangPayOrder.entity;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author MXF
 * @date 2026/3/8
 */
@Data
@ConfigurationProperties(prefix = "taikang")
public class TaiKangPayConfig {
    private String refundCallback;
}
