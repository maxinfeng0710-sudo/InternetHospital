package com.zeroy.huamei.shop.dto;

import lombok.Data;
import java.util.Date;

import java.math.BigDecimal;

@Data
public class InvoiceDataDTO {

    // 税号
    private String taxId;

    // 抬头
    private String title;

    // 邮箱 (若填写了邮箱地址, 系统不会自动发送电子发票至邮箱, 而是由运营人员手工发送) (非必填)
    private String email;

    /**关联ID**/
    private String huameiOrderId;

    //来源 1、企业 2、个人
    private String type;

    /**是否需要发票 1、需要 2、不需要**/
    private Integer statue;

    //应付金额
    private BigDecimal totalAmount;

    //物流金额
    private BigDecimal expressAmount;

    //下单时间
    private Date placeOrderData;

    //发送渠道
    private String sendType;

    /**1、商城 2、处方**/
    private String source;

    /**发送状态 1、发送 2、未发送**/
    private Integer sendStatue;


    /**
     * 发送渠道  QIANBAISUI
     */
    public static final String FP_QIANBAISUI = "QBS";
    /**
     * 微保 WBFP
     */
    public static final String FP_WBFP = "WB";
    /**
     * 数维康发票  SWKFP
     */
    public static final String FP_SWKFQ = "SWK";
    /**
     * 发送状态 1、发送
     */
    public static final Integer SEND_STATUE_ONE = 1;
    /**
     * 发送状态 2、未发送
     */
    public static final Integer SEND_STATUE_TWO = 2;

    /**
     * 是否需要发票 1、需要
     */
    public static final String STATUE_ONE = "1";
    /**
     * 是否需要发票 2、不需要
     */
    public static final String STATUE_TWO = "2";

}
