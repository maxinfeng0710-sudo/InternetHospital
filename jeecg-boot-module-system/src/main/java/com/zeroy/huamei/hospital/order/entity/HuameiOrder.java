package com.zeroy.huamei.hospital.order.entity;

import cn.hutool.core.util.IdcardUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.familyfiles.dto.InsuranceCalcResponseDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.util.encryption.AesEncryptUtil;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 订单表
 * @Author: lty
 * @Date: 2023-03-09
 */
@Data
@TableName("huamei_order")
public class HuameiOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @Excel(name = "ID", width = 15)
    @ApiModelProperty(value = "ID")
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     * 处方ID
     */
    @Excel(name = "处方ID", width = 15)
    @ApiModelProperty(value = "处方ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long prescriptionId;
    /**
     * 地址ID
     */
    @Excel(name = "地址ID", width = 15)
    @ApiModelProperty(value = "地址ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long addressId;

    /**
     * 地址ID
     */
    @Excel(name = "地址ID(医生)", width = 15)
    @ApiModelProperty(value = "地址ID(医生)")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long addressDoctorId;
    /**
     * 支付状态
     */
    @Excel(name = "支付状态", width = 15)
    @ApiModelProperty(value = "支付状态")
    private Integer status;
    /**
     * 交易单号
     */
    @Excel(name = "交易单号", width = 15)
    @ApiModelProperty(value = "交易单号")
    private String transactionNo;

    /**三方订单号*/
    private String thirdPartyId;

    // 商户订单号
    private String outTradeNo;
    /**
     * 药品金额
     */
    @Excel(name = "药品金额", width = 15)
    @ApiModelProperty(value = "药品金额")
    private BigDecimal medicalAmount;
    /**
     * 物流金额
     */
    @Excel(name = "物流金额", width = 15)
    @ApiModelProperty(value = "物流金额")
    private BigDecimal expressAmount;

    /**
     * AIA定制服务费
     */
    @Excel(name = "AIA定制服务费", width = 15)
    @ApiModelProperty(value = "AIA定制服务费")
    private BigDecimal commissionFee;

    // AIA定制服务费商户订单号
    private String feeOutTradeNo;

    // AIA定制服务费状态
    private Integer feeStatus;

    /**
     * AIA交易单号
     */
    @Excel(name = "AIA交易单号", width = 15)
    @ApiModelProperty(value = "交易单号")
    private String feeTransactionNo;

    /**
     * AIA交易时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "交易时间")
    private Date feePayTime;

    /**
     * 总金额
     */
    @Excel(name = "总金额", width = 15)
    @ApiModelProperty(value = "总金额")
    private BigDecimal totalAmount;

    /**
     * 京东物流类型ed-m-0001特惠送、ed-m-0002、特惠送
     */
    @Excel(name = "京东物流类型", width = 15)
    @ApiModelProperty(value = "京东物流类型")
    private String typeLogistics;
    /**
     * 创建时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
    /**
     * 交易时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "交易时间")
    private Date payTime;


    // 商家ID(药房网独特属性)
    private String storeId;

    // 物流ID(药房网独特属性)
    private String logisticsId;

    // 原总价
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal originalAmount;
    // 保险赔付金额
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal insuranceClaim;
    public BigDecimal getInsuranceClaim() {
        return this.insuranceClaim == null ? BigDecimal.ZERO : this.insuranceClaim;
    }
    // 商品优惠金额
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal medicalDiscount;
    public BigDecimal getMedicalDiscount() {
        return this.medicalDiscount == null ? BigDecimal.ZERO : this.medicalDiscount;
    }
    // 物流优惠金额
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal expressDiscount;
    public BigDecimal getExpressDiscount() {
        return this.expressDiscount == null ? BigDecimal.ZERO : this.expressDiscount;
    }
    // 总优惠金额
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalDiscount;
    // 优惠活动ID（业务系统的计算价格id，支付前需校验是否有效）
    @JsonSerialize(using = ToStringSerializer.class)
    private Integer discountId;

    public HuameiOrder(){}

    public HuameiOrder(Long prescriptionId){
        this.prescriptionId = prescriptionId;
        this.status = ConstantUtil.PRESCRIPTION_ORDER_STATUS_UNPAID;
        this.createTime = new Date();
    }

    public void setDiscountPrice(InsuranceCalcResponseDTO calcResponse) {
        this.originalAmount = calcResponse.getOriginalAmount();
        this.insuranceClaim = calcResponse.getInsuranceClaim();
        this.medicalDiscount = calcResponse.getMedicalDiscount();
        // 对于原本就免运费的，不再重新设置物流优惠
        if (this.expressAmount.compareTo(BigDecimal.ZERO) != 0) {
            this.expressDiscount = calcResponse.getExpressDiscount();
        }
        this.totalDiscount = calcResponse.getTotalDiscount();
        this.discountId = calcResponse.getId();
        this.setTotalAmount(calcResponse.getActualAmount());
    }

    public static void main(String[] args) {


        int sex = IdcardUtil.getAgeByIdCard(AesEncryptUtil.desEncrypt("cOaqVEUyliugOX59Xdslz4UHcbtxIl2uT0FdOLZqNnU="));
        System.out.printf("" + sex);
    }
}
