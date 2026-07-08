package com.zeroy.huamei.hospital.rpc.dingdang.dto.req;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 订单取消接口 、订单状态查询接口
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderOpenInvoice implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 	三方订单id
     */
    private String thirdpartyOrderId;

    /**
     * 接收发票信息的邮箱
     */
    private String userEmail;

    /**
     * 	发票类型：1为企业 2为个人
     */
    private String invoiceType;

    /**
     * 发票抬头
     */
    private String invoiceTitle;

    /**
     * 企业税号
     */
    private String userTaxNum;
}
