package com.zeroy.huamei.hospital.api.weiBao.dto;

import com.zeroy.huamei.hospital.rpc.webao.dto.req.BaseSign;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PayNotifyDTO extends BaseSign {

    /**
     * 商户Id
     */
    private String mchId;

    /**
     * 支付代号
     */
    private String mchCode;

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 应用代号
     */
    private String appCode;

    /**
     * 支付方式
     */
    private String payCode;

    /**
     * 支付订单ID
     */
    private String payOrderId;

    /**
     * 支付订单号
     */
    private String payOrderNo;

    /**
     * 支付渠道订单号
     */
    private String channelPayOrderNo;

    /**
     * 支付状态
     */
    private Integer payStatus;  //PayStatusEnum.class

    /**
     * 商品标题
     */
    private String subject;

    /**
     * 商品描述
     */
    private String body;

    /**
     * 支付金额
     */
    private BigDecimal amount;

    /**
     * 创建时间
     */
    private String createTime;

    /**
     * 支付时间
     */
    private String successTime;
}
