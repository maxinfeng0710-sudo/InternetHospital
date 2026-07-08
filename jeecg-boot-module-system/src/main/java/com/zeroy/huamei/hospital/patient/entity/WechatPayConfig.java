package com.zeroy.huamei.hospital.patient.entity;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Data;

@Data
@ConfigurationProperties(prefix = "wxpay")
public class WechatPayConfig {
    private String appIdMiniapp;
    private String mchId;
    private String mchKey;
    private String keyPath;
    private String privateKeyPath;
    private String privateCertPath;
    private String interrogationNotifyUrl;
    private String prescriptionNotifyUrl;
    private String qianbsShopNotifyUrl;
    private String refundNotifyUrl;
    private String optometryNotifyUrl;
    private String taiKangNotifyUrl;
    private String hcUnitID;
    private String guanWangNotifyUrl;
    private String externalAppNotifyUrl;
    private String h5hlwyyPayHost;
    private String onlineRefundNotifyUrl;
    private String shuwkShopNotifyUrl;
    private String taiKangRefundNotifyUrl;
    private String prescriptionNotifyH5Url;
    private String commissionFeeNotifyUrl;
    private String refundFeeNotifyUrl;
}
