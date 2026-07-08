package com.zeroy.huamei.hospital.prescription.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 西药处方明细
 * @Author: lty
 * @Date: 2023-03-09
 */
@Data
public class WesternPrescriptionItemVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "处方药品ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @ApiModelProperty(value = "药品名")
    private String generalName;
    @ApiModelProperty(value = "品牌名")
    private String brandName;
    @ApiModelProperty(value = "规格")
    private String spec;
    @ApiModelProperty(value = "来源")
    private Integer source;
    @ApiModelProperty(value = "药物使用总剂量")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalDose;
    @ApiModelProperty(value = "药物使用次剂量")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal secondaryDose;
    @ApiModelProperty(value = "用药方式")
    private String wayTo;
    @ApiModelProperty(value = "药物使用频次")
    private String useFrequency;
    @ApiModelProperty(value = "药物使用剂量单位")
    private String doseUnit;
    @ApiModelProperty(value = "单位")
    private String unit;
    @ApiModelProperty(value = "药品ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long baseId;
    @ApiModelProperty(value = "总价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalPrice;
    // 天数
    private Integer days;

    @ApiModelProperty(value = "单价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal retailPrice;
    @ApiModelProperty(value = "批准文号")
    private String approvalNumber;
    @ApiModelProperty(value = "药品⽣产⼚家")
    private String productArea;

    // 商户ID
    private Long merchantId;

    // 商户ID
    private Long shopId;

    private BigDecimal originalTotalPrice;

    // 配送方式：1.同城配送；2.物流配送
    private Integer deliveryType;

    //划线价
    private BigDecimal originalPrice;

    private BigDecimal price;

    //医生端展示价格
    private BigDecimal displayPrice;

    //商品原价-非划线价
    private BigDecimal originalPriceNonScribed;

    private Long interrogationId;

    @ApiModelProperty(value = "商品名")
    private String chineseName;

    @ApiModelProperty(value = "剂型")
    private String medicalPotionType;

    public WesternPrescriptionItemVO(){}

    public WesternPrescriptionItemVO(WesternPrescriptionItem item){
        this.id = item.getId();
        this.totalDose = item.getTotalDose();
        this.secondaryDose = item.getSecondaryDose();
        this.wayTo = item.getWayTo();
        this.useFrequency = item.getUseFrequency();
        this.doseUnit = item.getDoseUnit();
        this.unit = item.getUnit();
        this.baseId = item.getCodexId();
        this.days = item.getDays();
        this.merchantId = item.getMerchantId();
        this.retailPrice = item.getRetailPrice();
        this.totalPrice = item.getTotalPrice();
    }
}
