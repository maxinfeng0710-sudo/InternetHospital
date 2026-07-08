package com.zeroy.huamei.hospital.prescription.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author lty
 */
@Data
public class PrescriptionForPatientVO {

    // 就诊人姓名
    private String patientName;

    // 就诊人性别
    private String patientSex;

    // 就诊人年龄
    private Integer patientAge;

    // 诊断结果
    private String diagnosis;

    // 证型
    private String syndromeType;

    // 开方医师
    private String openDoctorName;

    // 初审药师
    private String examineDoctor;

    // 复审药师
    private String reviewDoctor;

    private String pdfPath;

    private Integer recipeType;

    private String caPdfFilePath;

    // 处方药品列表
    private List<WesternPrescriptionItemForPatientVO> items;

    private ChinesePrescriptionInstructionVO instruction;

    public void setItems(List<WesternPrescriptionItemVO> items){
        this.items = new ArrayList<>();
        for (WesternPrescriptionItemVO item : items) {
            WesternPrescriptionItemForPatientVO vo = new WesternPrescriptionItemForPatientVO();
            vo.setGeneralName(item.getGeneralName());
            vo.setSpec(item.getSpec());
            vo.setTotalDose(item.getTotalDose());
            vo.setUnit(item.getUnit());
            vo.setWayTo(item.getWayTo());
            vo.setSecondaryDose(item.getSecondaryDose());
            vo.setDoseUnit(item.getDoseUnit());
            vo.setDoseUnit(item.getDoseUnit());
            vo.setUseFrequency(item.getUseFrequency());
            vo.setDays(item.getDays());
            vo.setAmount(item.getTotalPrice().stripTrailingZeros());
            vo.setOriginalAmount(item.getOriginalTotalPrice());
            this.items.add(vo);
        }
    }

}
