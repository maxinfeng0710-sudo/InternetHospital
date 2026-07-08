package com.zeroy.huamei.hospital.doctor.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionInstruction;
import com.zeroy.huamei.hospital.prescription.entity.ChinesePrescriptionItem;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ChinesePrescriptionDTO {

    // 问诊ID
    @NotNull(message = "interrogationId：问诊ID不可为空")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long interrogationId;

    // 问诊ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long prescriptionId;

    // 剂型：制丸/代煎/自煎
    @NotEmpty(message = "dosageForm：剂型不可为空")
    private String dosageForm;

    // 用药总量：1（剂）
    @NotNull(message = "totalDose：用药总量不可为空")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalDose;

    // 用药总量剂量单位：剂
    @NotEmpty(message = "totalDoseUnit：用药总量剂量单位不可为空")
    private String totalDoseUnit;

    // 用药方法：煎服
    @NotEmpty(message = "wayTo：用药方法不可为空")
    private String wayTo;

    // 用药频次：1日1剂
    @NotEmpty(message = "useFrequency：用药频次不可为空")
    private String useFrequency;

    // 单剂频次：1日3次
    @NotEmpty(message = "doseFrequency：单剂频次不可为空")
    private String doseFrequency;

    // 每次剂量：120（ml）
    @NotNull(message = "eachDose：每次剂量不可为空")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal eachDose;

    // 每次剂量单位：ml
    @NotEmpty(message = "eachDoseUnit：每次剂量单位不可为空")
    private String eachDoseUnit;

    // 用药天数：2（天）
    @NotEmpty(message = "days：用药天数不可为空")
    private String days;

    // 煎药费
    private BigDecimal decoctingAmount;

    @NotNull(message = "items：所选药品不可为空")
    private List<ChinesePrescriptionItem> items;

    public ChinesePrescriptionDTO(){}

    public ChinesePrescriptionDTO(ChinesePrescriptionInstruction instruction, List<ChinesePrescriptionItem> items){
        this.dosageForm = instruction.getDosageForm();
        this.totalDose = instruction.getTotalDose();
        this.totalDoseUnit = instruction.getTotalDoseUnit();
        this.wayTo = instruction.getWayTo();
        this.useFrequency = instruction.getUseFrequency();
        this.doseFrequency = instruction.getDoseFrequency();
        this.eachDose = instruction.getEachDose();
        this.eachDoseUnit = instruction.getEachDoseUnit();
        this.days = instruction.getDays();
        this.items = items;
    }

}
