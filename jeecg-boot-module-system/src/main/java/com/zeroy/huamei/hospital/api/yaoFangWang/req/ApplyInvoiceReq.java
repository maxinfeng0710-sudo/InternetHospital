package com.zeroy.huamei.hospital.api.yaoFangWang.req;

import lombok.Data;

/**
 * 发票接口入参
 * 接口名：guest.hhzk.hhzkapi.applyInvoice
 */
@Data
public class ApplyInvoiceReq {
    /**
     * 药房网订单号
     */
    private String orderno;
    /**
     * 第三方用户 ID
     */
    private String userid;
    /**
     * 发票抬头
     */
    private String invoice_title;
}