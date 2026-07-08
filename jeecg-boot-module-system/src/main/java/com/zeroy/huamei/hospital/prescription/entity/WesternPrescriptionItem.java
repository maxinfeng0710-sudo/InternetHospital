package com.zeroy.huamei.hospital.prescription.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.doctor.entity.Recipe;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 西药处方明细
 * @Author: lty
 * @Date: 2023-03-09
 */
@Data
@TableName("western_prescription_item")
public class WesternPrescriptionItem implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @Excel(name = "ID", width = 15)
    @ApiModelProperty(value = "ID")
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 处方ID
     */
    @Excel(name = "处方ID", width = 15)
    @ApiModelProperty(value = "处方ID")
    private Long prescriptionId;
    /**
     * 药品ID
     */
    @Excel(name = "药品ID", width = 15)
    @ApiModelProperty(value = "药品ID")
    private Long codexId;
    // 问诊ID
    @Excel(name = "问诊ID", width = 15)
    @ApiModelProperty(value = "问诊ID")
    private Long interrogationId;
    /**
     * 药物使用次剂量
     */
    @Excel(name = "药物使用次剂量", width = 15)
    @ApiModelProperty(value = "药物使用次剂量")
    private BigDecimal secondaryDose;
    /**
     * 药物使用剂量单位
     */
    @Excel(name = "药物使用剂量单位", width = 15)
    @ApiModelProperty(value = "药物使用剂量单位")
    private String doseUnit;
    /**
     * 药物使用频次
     */
    @Excel(name = "药物使用频次", width = 15)
    @ApiModelProperty(value = "药物使用频次")
    private String useFrequency;
    /**
     * 用药途径
     */
    @Excel(name = "用药途径", width = 15)
    @ApiModelProperty(value = "用药途径")
    private String wayTo;
    /**
     * 药物使用总剂量
     */
    @Excel(name = "药物使用总剂量", width = 15)
    @ApiModelProperty(value = "药物使用总剂量")
    private BigDecimal totalDose;
    /**
     * 用药天数
     */
    @Excel(name = "用药天数", width = 15)
    @ApiModelProperty(value = "用药天数")
    private Integer days;
    /**
     * 单位
     */
    @Excel(name = "单位", width = 15)
    @ApiModelProperty(value = "单位")
    private String unit;
    /**
     * 零售价
     */
    @Excel(name = "零售价", width = 15)
    @ApiModelProperty(value = "零售价")
    private BigDecimal retailPrice;
    /**
     * 总价
     */
    @Excel(name = "总价", width = 15)
    @ApiModelProperty(value = "总价")
    private BigDecimal totalPrice;
    /**
     * 创建时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    private BigDecimal originalTotalPrice;

    //商品原价-非划线价
    private BigDecimal originalPriceNonScribed;

    //管理子店铺ID
    private Long merchantId;

    public WesternPrescriptionItem(){}

    public WesternPrescriptionItem(Recipe recipe){
        this.codexId = recipe.getBaseId();
        this.wayTo = recipe.getWayTo();
        this.useFrequency = recipe.getUseFrequency();
        this.prescriptionId = recipe.getPrescriptionId();
        this.interrogationId = recipe.getInterrogationId();
        this.secondaryDose = recipe.getSecondaryDose();
        this.days = recipe.getDays();
        this.totalDose = recipe.getTotalDose();
        this.createTime = new Date();
        this.doseUnit = recipe.getDoseUnit();
    }

    public void copyFrom(Recipe recipe) {
        if (recipe.getBaseId() != null) {
            this.codexId = recipe.getBaseId();
        }
        this.wayTo = recipe.getWayTo();
        this.useFrequency = recipe.getUseFrequency();
        this.prescriptionId = recipe.getPrescriptionId();
        this.interrogationId = recipe.getInterrogationId();
        this.secondaryDose = recipe.getSecondaryDose();
        this.days = recipe.getDays();
        this.totalDose = recipe.getTotalDose();
        this.doseUnit = recipe.getDoseUnit();
    }
}
