package com.zeroy.huamei.hospital.prescription.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 中药处方明细
 * @Author: lty
 * @Date: 2023-09-05
 */
@Data
@TableName("chinese_prescription_item")
public class ChinesePrescriptionItem implements Serializable {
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
     * 药品ID
     */
    @Excel(name = "药品ID", width = 15)
    @ApiModelProperty(value = "药品ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long codexId;

    /**
     * 克重：6（g)
     */
    @Excel(name = "克重：6（g)", width = 15)
    @ApiModelProperty(value = "克重：6（g)")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal weight;

    /**
     * 数量单位
     */
    private String weightUnit;

    /**
     * 特殊煎法
     */
    @Excel(name = "特殊煎法", width = 15)
    @ApiModelProperty(value = "特殊煎法")
    private String decoctingMethod;

    /**
     * 零售价
     */
    @Excel(name = "零售价", width = 15)
    @ApiModelProperty(value = "零售价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal retailPrice;

    /**
     * 总价
     */
    @Excel(name = "总价", width = 15)
    @ApiModelProperty(value = "总价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalPrice;

    // 排序
    private Integer itemSort;

    @TableField(exist = false)
    private String generalName;

    public void setCodexBase(CodexBase base) {
        this.retailPrice = base.getPrice();
        if (weight == null) {
            weight = BigDecimal.ZERO;
        }
        this.totalPrice = base.getPrice().multiply(weight);
        this.generalName = base.getGeneralName();
    }

}
