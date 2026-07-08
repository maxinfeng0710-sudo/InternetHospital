package com.zeroy.huamei.hospital.prescription.dto;

import lombok.Data;

@Data
public class CaseRemarkDTO {
    private Long id;
    private Long prescriptionId;
    private String suggest;
    // 商户id
    private String merchantId;
    // 店铺类型
    private Integer source;
}
