package com.zeroy.huamei.shop.dto;

import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author MXF
 * @date 2025/11/21
 */
@Data
public class SwkDataDTO {
    /**
     * 订单号
     */
    @Excel(name = "订单ID",  width = 15)
    private Integer id;
    /**
     * 病历开具时间
     */
    @Excel(name = "病历开具时间", width = 30, format = "yyyy-MM-dd HH:mm:ss")
    private Date medicalRecordTime;
    // 支付状态：1-未支付；2-已支付；3-已退款；4-已超时取消
    private Integer status;

    // 物流状态：0-未发货；1-已发货；2-已退回；3-已送达
    private Integer deliveryStatus;
    /**
     * 支付时间
     */
    @Excel(name = "支付时间", width = 30, format = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;
    /**
     * 快递公司
     */
    @Excel(name = "快递公司",  width = 15)
    private String courierCompany;
    /**
     * 收货人
     */
    @Excel(name = "收货人",  width = 15)
    private String consignee;
    /**
     * 手机号
     */
    @Excel(name = "手机号",  width = 15)
    private String phone;

    /**
     * 状态描述
     */
    @Excel(name = "订单状态",  width = 15)
    private String statusDescription;
    /**
     * 订单金额
     */
    @Excel(name = "订单金额",  width = 15)
    private BigDecimal totalAmount;
    /**
     * 物流单号
     */
    @Excel(name = "物流单号",  width = 15)
    private String trackingNumber;


    @Excel(name = "收货地址",  width = 15)
    private String consigneeAddress;
    /**
     * 病历
     */
    @Excel(name = "病历",  width = 15)
    private String caPdfFilePath;


    private Date expireTime;


    /**
     * 税号
     */
    @Excel(name = "税号",  width = 15)
    private String fpTaxId;

    /**
     * 抬头
     */
    @Excel(name = "抬头",  width = 15)
    private String fpTitle;

    /**
     * 抬头类型 1:企业 2:个人
     */
    @Excel(name = "抬头类型",  width = 15,dicCode = "fp_source")
    private String fpSource;

    /**
     * 邮箱
     */
    @Excel(name = "邮箱",  width = 15)
    private String fpEmail;

    /**
     * 是否需要发票  1:需要 2:不需要
     */
    private Integer fpStatue;

}
