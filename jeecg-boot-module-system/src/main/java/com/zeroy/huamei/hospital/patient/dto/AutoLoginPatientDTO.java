package com.zeroy.huamei.hospital.patient.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class AutoLoginPatientDTO {
    @NotBlank(message = "telephone不可为空")
    private String telephone;
    @NotBlank(message = "wechatId不可为空")
    private String wechatId;
    @NotNull(message = "timestamp不可为空")
    private Long timestamp;
    @NotBlank(message = "sign不可为空")
    private String sign;
    @NotBlank(message = "sysOrgCode不可为空")
    private String sysOrgCode;
}
