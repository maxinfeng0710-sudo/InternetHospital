package com.zeroy.huamei.hospital.api.dingdang.param;

import lombok.Data;

/**
 * 发票信息同步参数
 */
@Data
public class InvoiceSyncParam {

    /**
     * 三方订单id
     */
    private String thirdOrderId;

    /**
     * 叮当订单id
     */
    private String ddOrderId;

    /**
     * 发票二维码url
     */
    private String invoiceUrl;

    /**
     * 发票内容
     */
    private String invoiceContent;

    /**
     * 发票号
     */
    private String invoiceNo;

    /**
     * 发票代码
     */
    private String invoiceCode;

    /**
     * 发票日期
     */
    private String invoiceDate;

    /**
     * 发票金额
     */
    private String taxAmount;

    /**
     * 销售方名称
     */
    private String sellerName;

    /**
     * 发票下载地址
     */
    private String downloadUrl;
}
