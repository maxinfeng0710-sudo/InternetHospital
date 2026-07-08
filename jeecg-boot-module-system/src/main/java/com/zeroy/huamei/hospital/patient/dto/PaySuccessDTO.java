package com.zeroy.huamei.hospital.patient.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class PaySuccessDTO {
    @NotBlank(message = "transactionId不可为空！")
    private String transactionId;
    @NotBlank(message = "id不可为空！")
    private Long id;
}
