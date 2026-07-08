package com.zeroy.huamei.hospital.prescription.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 中药处方明细
 * @Author: lty
 * @Date: 2023-09-06
 */
@Data
public class ChinesePrescriptionItemVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "药品名")
    private String generalName;

    @ApiModelProperty(value = "克重：6（g)")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal weight;

    private String weightUnit;

    @ApiModelProperty(value = "特殊煎法")
    private String decoctingMethod;

    public ChinesePrescriptionItemVO(){}

    public ChinesePrescriptionItemVO(ChinesePrescriptionItem item){
        this.generalName = item.getGeneralName();
        this.weight = item.getWeight();
        this.decoctingMethod = item.getDecoctingMethod();
        this.weightUnit = item.getWeightUnit();
    }

}
