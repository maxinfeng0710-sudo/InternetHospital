package com.zeroy.huamei.hospital.doctor.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class InsuranceIcdDTO {

    // 疾病
    private String disease;

    // ICD编码
    private String icd;

    public InsuranceIcdDTO(){}

    public InsuranceIcdDTO(JSONObject jsonObject){
        this.disease = jsonObject.getString("disease");
        this.icd = jsonObject.getString("icd");
    }
}
