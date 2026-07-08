package com.zeroy.huamei.hospital.api.yaoFangWang.req;

import lombok.Data;

/**
 * 获取支付链接接口入参
 * 接口名：guest.hhzk.hhzkapi.getpaymentUrl
 */
@Data
public class GetPaymentUrlReq {
    /**
     * 药房网订单号
     */
    private String orderno;
    /**
     * 第三方用户 ID
     */
    private String userid;

    /**
     * 微信用户的openid
     */
    private String wx_openid;

    /**
     *支持传"h5","miniAppWX”
     */
    private String client_source;
}
