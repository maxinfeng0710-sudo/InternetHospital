package com.zeroy.huamei.hospital.rpc.prescriptionCenter.dto.prescription;

import com.alibaba.fastjson.annotation.JSONField;
import com.zeroy.huamei.hospital.medicalRecord.entity.MedicalRecord;
import lombok.Data;

@Data
public class PrescriptionCenterDiagnoseDTO {
    // 主诊断优先，⾃定义顺序，从1开始
    @JSONField(name = "SeqNo")
    private Integer SeqNo;
    // 0-idc10
    @JSONField(name = "Type")
    private Integer Type;
    // 当type = 0时，code为ICD10编码
    @JSONField(name = "Code")
    private String Code;
    // 当type=0时，Name就是标准ICD10.xls中的icd_name；
    @JSONField(name = "Name")
    private String Name;

    public PrescriptionCenterDiagnoseDTO(){}

    public PrescriptionCenterDiagnoseDTO(MedicalRecord medicalRecord){
        this.SeqNo = 1;
        this.Type = 0;
        this.Code = medicalRecord.getDiagnosticCode();
        this.Name = medicalRecord.getDiagnosis();
    }

}
