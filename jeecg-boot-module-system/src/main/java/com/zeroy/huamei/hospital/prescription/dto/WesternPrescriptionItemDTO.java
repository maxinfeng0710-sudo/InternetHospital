package com.zeroy.huamei.hospital.prescription.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.codex.entity.CodexJiuzt;
import com.zeroy.huamei.hospital.codex.entity.CodexQianbs;
import com.zeroy.huamei.hospital.prescription.entity.WesternPrescriptionItem;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 西药处方明细
 * @Author: lty
 * @Date: 2023-03-09
 */
@Data
public class WesternPrescriptionItemDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "药品ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long codexId;
    @ApiModelProperty(value = "药物使用总剂量")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalDose;
    @ApiModelProperty(value = "药物使用次剂量")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal secondaryDose;
    @ApiModelProperty(value = "用药途径")
    private String wayTo;
    @ApiModelProperty(value = "药物使用频次")
    private String useFrequency;
    @ApiModelProperty(value = "药物使用剂量单位")
    private String doseUnit;
    @ApiModelProperty(value = "用药天数")
    private Integer days;
    @ApiModelProperty(value = "单位")
    private String unit;
    @ApiModelProperty(value = "规格")
    private String spec;
    @ApiModelProperty(value = "药品名")
    private String generalName;
    @Excel(name = "零售价", width = 15)
    @ApiModelProperty(value = "零售价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal retailPrice;

    private CodexJiuzt codexJiuzt;
    private CodexQianbs codexQianbs;

    public WesternPrescriptionItemDTO(){}

    public WesternPrescriptionItemDTO(WesternPrescriptionItem item){
        this.codexId = item.getCodexId();
        this.totalDose = item.getTotalDose();
        this.secondaryDose = item.getSecondaryDose();
        this.wayTo = item.getWayTo();
        this.useFrequency = item.getUseFrequency();
        this.doseUnit = item.getDoseUnit();
        this.days = item.getDays();
        this.unit = item.getUnit();
        this.retailPrice = item.getRetailPrice();
    }
}
