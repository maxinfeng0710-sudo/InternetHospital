package com.zeroy.huamei.hospital.api.yaoFangWang.result;

import lombok.Data;

/**
 * 获取支付链接接口出参结果体
 */
@Data
public class GetPaymentUrlResult {
    /**
     * 药房网订单号
     */
    private String orderno;
    /**
     * 支付链接
     */
    private String pay_url;

    private String channelType;
}
