package com.zeroy.huamei.hospital.prescription.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.common.ConstantUtil;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author lty
 * 后台管理平台——福寿享和仟佰岁处方页面列表查询使用
 */
@Data
public class PrescriptionListVO {

    // 三方单号
    @Excel(name = "三方单号", width = 15)
    private String thirdPartyId;

    //用户端处方ID
    @Excel(name = "订单号", width = 15)
    private String huameiOrderId;

    // 开药时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "开药时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    private Date openingDate;

    @JsonSerialize(using = ToStringSerializer.class)
    @Excel(name = "处方编码", width = 15)
    private Long id;

    // 物流单号
    @Excel(name = "物流单号", width = 15)
    private String expressCode;

    // 医生
    @Excel(name = "医生", width = 15)
    private String doctorName;

    // 患者
    @Excel(name = "患者", width = 15)
    private String patientName;

    // 药品价格
    @JsonSerialize(using = ToStringSerializer.class)
    @Excel(name = "商品价格", width = 15)
    private BigDecimal medicalAmount;

    /**
     * 是否支持线上退款（true-支持，false-不支持）
     */
    private Boolean supportOnlineRefund;

    /**
     * 是否支持用户发货前取消订单（true-支持，false-不支持）
     */
    private Boolean supportCancelBeforeDelivery;

    //物流节点
    List<LogisticsTrajectoryVO> logisticsTrajectory;

    //AIA服务费
    private String commissionFee;

    //AIA状态
    private String feeStatus;


    public String getMedicalAmount() {
        if (this.medicalAmount == null) {
            return "";
        }
        return this.medicalAmount.stripTrailingZeros().toPlainString();
    }

    // 药品价格
    @Excel(name = "代煎费金额", width = 15)
    private BigDecimal decoctingAmount;

    public String getDecoctingAmount() {
        if (this.decoctingAmount == null) {
            return "";
        }
        return this.decoctingAmount.stripTrailingZeros().toPlainString();
    }

    // 运费
    @JsonSerialize(using = ToStringSerializer.class)
    @Excel(name = "物流金额", width = 15)
    private BigDecimal expressAmount;

    public String getExpressAmount() {
        if (this.expressAmount == null) {
            return "";
        }
        return this.expressAmount.stripTrailingZeros().toPlainString();
    }

    @JsonSerialize(using = ToStringSerializer.class)
    @Excel(name = "保险赔付金额", width = 15)
    private BigDecimal insuranceClaim;

    public String getInsuranceClaim() {
        if (this.insuranceClaim == null) {
            return "";
        }
        return this.insuranceClaim.stripTrailingZeros().toPlainString();
    }

    @JsonSerialize(using = ToStringSerializer.class)
    @Excel(name = "商品优惠金额", width = 15)
    private BigDecimal medicalDiscount;

    public String getMedicalDiscount() {
        if (this.medicalDiscount == null) {
            return "";
        }
        return this.medicalDiscount.stripTrailingZeros().toPlainString();
    }

    @JsonSerialize(using = ToStringSerializer.class)
    @Excel(name = "物流优惠金额", width = 15)
    private BigDecimal expressDiscount;

    public String getExpressDiscount() {
        if (this.expressDiscount == null) {
            return "";
        }
        return this.expressDiscount.stripTrailingZeros().toPlainString();
    }

    @JsonSerialize(using = ToStringSerializer.class)
    @Excel(name = "总金额", width = 15)
    private BigDecimal totalAmount;

    public String getTotalAmount() {
        if (this.totalAmount == null) {
            return "";
        }
        return this.totalAmount.stripTrailingZeros().toPlainString();
    }

    // 药品来源
    @Excel(name = "处方来源", width = 20, dicCode = "codex_source")
    private Integer medicalSource;

    // 药品来源
    @Excel(name = "分店", width = 20)
    private String shopName;

    // 支付时间
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "缴费时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;

    @JsonIgnore
    private Integer orderStatus;

    @JsonIgnore
    private Integer prescriptionStatus;

    @JsonIgnore
    private Integer expressStatus;

    @Excel(name = "处方状态", width = 20, dicCode = "logistics_status")
    private Integer status;

    // 快递公司
    @Excel(name = "快递公司", width = 20)
    private String delivery;

    // 收货人
    @Excel(name = "收货人", width = 20)
    private String receiver;
    // 收货人手机号
    @Excel(name = "收货人手机号", width = 20)
    private String receiverMobile;
    // 收货人地址
    @Excel(name = "收货人地址", width = 20)
    private String receiverAddress;
    // 收货人
    @Excel(name = "收货人(医生)", width = 20)
    private String receiverDoctor;
    // 收货人手机号
    @Excel(name = "收货人手机号(医生)", width = 20)
    private String receiverMobileDoctor;
    // 收货人地址
    @Excel(name = "收货人地址(医生)", width = 20)
    private String receiverAddressDoctor;

    // 处方类型：1-西药；3-草药
    private Integer recipeType;

    @Excel(name = "渠道", width = 20, dicCode = "channel")
    private Integer source;

    /**是否需要发票 1、需要 2、不需要**/
    @Excel(name = "是否需要发票", width = 20, dicCode = "fp_statue")
    private String fpStatue;

    /**税号**/
    @Excel(name = "税号", width = 20)
    private String fpTaxId;

    /**抬头**/
    @Excel(name = "抬头", width = 20)
    private String fpTitle;

    /**电子邮箱**/
    @Excel(name = "电子邮箱", width = 20)
    private String fpEmail;

    /**抬头类型 1、企业 2、个人**/
    @Excel(name = "抬头类型", width = 20, dicCode = "fp_source")
    private String fpSource;

    // 退款备注
    @Excel(name = "退款原因", width = 15)
    private String refundRemark;

    @Excel(name = "配送方式",width = 15)
    private String deliveryType;

    // 1-待支付；2-配货中；3-配送中；8-已完成；9-已过期
    public Integer getStatus(){
        if (prescriptionStatus == ConstantUtil.PRESCRIPTION_STATUS_EXPIRED) {
            return 9;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_UNPAID) {
            return 1;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID
                && expressStatus == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING) {
            return 2;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID
                && expressStatus == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_DISPENSING) {
            return 3;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID
                && expressStatus == ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_SEND_POST) {
            return 8;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_REFUND) {
            return 10;
        }
        if (orderStatus == ConstantUtil.PRESCRIPTION_ORDER_STATUS_FIFTEEN) {
            return 15;
        }
        return -1;
    }

}
