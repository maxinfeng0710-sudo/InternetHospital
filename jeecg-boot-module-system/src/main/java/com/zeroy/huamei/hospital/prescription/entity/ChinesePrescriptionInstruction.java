package com.zeroy.huamei.hospital.prescription.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.doctor.dto.ChinesePrescriptionDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 中药处方用法用量
 * @Author: lty
 * @Date: 2023-09-05
 */
@Data
@TableName("chinese_prescription_instruction")
public class ChinesePrescriptionInstruction implements Serializable {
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

    // 剂型：制丸/代煎/自煎
    private String dosageForm;

    // 用药总量：1（剂）
    private BigDecimal totalDose;

    // 用药总量剂量单位：剂
    private String totalDoseUnit;

    // 用药方法：煎服
    private String wayTo;

    // 用药频次：1日1剂
    private String useFrequency;

    // 单剂频次：1日3次
    private String doseFrequency;

    // 每次剂量：120（ml）
    private BigDecimal eachDose;

    // 每次剂量单位：ml
    private String eachDoseUnit;

    // 用药天数：2（天）
    private String days;

    // 煎药费
    private BigDecimal decoctingAmount;

    public ChinesePrescriptionInstruction(){}

    public ChinesePrescriptionInstruction(ChinesePrescriptionDTO dto){
        this.dosageForm = dto.getDosageForm();
        this.totalDose = dto.getTotalDose();
        this.totalDoseUnit = dto.getTotalDoseUnit();
        this.wayTo = dto.getWayTo();
        this.useFrequency = dto.getUseFrequency();
        this.doseFrequency = dto.getDoseFrequency();
        this.eachDose = dto.getEachDose();
        this.eachDoseUnit = dto.getEachDoseUnit();
        this.days = dto.getDays();
        this.decoctingAmount = dto.getDecoctingAmount();
    }
}
