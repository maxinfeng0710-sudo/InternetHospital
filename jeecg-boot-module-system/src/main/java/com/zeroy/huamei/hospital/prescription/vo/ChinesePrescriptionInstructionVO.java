package com.zeroy.huamei.hospital.prescription.vo;

import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionInstruction;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @Description: 中药处方明细
 * @Author: lty
 * @Date: 2023-09-06
 */
@Data
public class ChinesePrescriptionInstructionVO implements Serializable {
    private static final long serialVersionUID = 1L;

    // 代煎/自煎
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

    private List<ChinesePrescriptionItemVO> items;

    public ChinesePrescriptionInstructionVO(){}

    public ChinesePrescriptionInstructionVO(ChinesePrescriptionInstruction instruction){
        this.dosageForm = instruction.getDosageForm();
        this.totalDose = instruction.getTotalDose();
        this.totalDoseUnit = instruction.getTotalDoseUnit();
        this.wayTo = instruction.getWayTo();
        this.useFrequency = instruction.getUseFrequency();
        this.doseFrequency = instruction.getDoseFrequency();
        this.eachDose = instruction.getEachDose();
        this.eachDoseUnit = instruction.getEachDoseUnit();
        this.days = instruction.getDays();
    }

}
