package com.zeroy.huamei.hospital.rpc.dingdang.dto.req;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 订单取消接口
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayUrlRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 三方订单id（必填，长度最大60） 是
     */
    private String thirdOrderId;

    /**
     * 支付成功后跳转页面（非微信小程序入口传参） 否
     */
    private String successPayUrl;

    /**
     * 支付失败后跳转页面（非微信小程序入口传参） 否
     */
    private String failPayUrl;

    /**
     * 微信小程序openId（微信小程序入口传参） 否
     */
    private String openId;

    /**
     * 微信小程序支付中转页path（微信小程序入口传参）否
     */
    private String wxPayPath;
}
