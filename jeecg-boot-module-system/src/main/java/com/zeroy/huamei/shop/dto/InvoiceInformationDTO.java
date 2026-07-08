package com.zeroy.huamei.shop.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class InvoiceInformationDTO {

    // 税号
    private String taxId;

    // 抬头
    private String title;

    // 邮箱 (若填写了邮箱地址, 系统不会自动发送电子发票至邮箱, 而是由运营人员手工发送) (非必填)
    private String email;

    /**关联ID**/
    private String huameiOrderId;

    /**1、商城 2、处方**/
    private String type;

    /**是否需要发票 1、需要 2、不需要**/
    private String statue;

    //应付金额
    private BigDecimal totalAmount;

    //物流金额
    private BigDecimal expressAmount;

    //下单时间
    private Date placeOrderData;

    //发送渠道
    private String sendType;

    //来源 1、企业 2、个人
    private String source;

    /**发送状态 1、发送 2、未发送**/
    private Integer sendStatue;

    //详情页面 再次申请发票
    private String applyAgain;

}
