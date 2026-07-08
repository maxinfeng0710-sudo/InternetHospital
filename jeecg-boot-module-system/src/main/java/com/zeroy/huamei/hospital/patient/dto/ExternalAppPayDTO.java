package com.zeroy.huamei.hospital.patient.dto;

import lombok.Data;

/**
 * @author MXF
 * @date 2025/6/5
 * 外部支付信息DTO
 */
@Data
public class ExternalAppPayDTO {
    /**
     * 商品描述
     */
    private String productDescription;

    /**
     * 订单号
     */
    private String orderId;

    /**
     * 回调链接
     */
    private String callbackUrl;

    /**
     * 金额
     */
    private Double payAmount;

    /**
     * 微信支付  openid
     */
    private String openId;

}
