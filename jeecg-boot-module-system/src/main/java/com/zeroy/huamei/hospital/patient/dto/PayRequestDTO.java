package com.zeroy.huamei.hospital.patient.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class PayRequestDTO {
    @NotBlank(message = "title不可为空！")
    private String title;
/*    @NotBlank(message = "openId不可为空！")*/
    private String openId;
    @NotNull(message = "id不可为空！")
    private Long id;
    //支付标识
    private String paymentIdentifier;
}
