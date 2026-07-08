package com.zeroy.huamei.hospital.doctor.dto;

import lombok.Data;

@Data
public class InsuranceDiseaseDTO {

    // 疾病
    private String disease;

    public InsuranceDiseaseDTO(){}

    public InsuranceDiseaseDTO(String disease){
        this.disease = disease;
    }
}
