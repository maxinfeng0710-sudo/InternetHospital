package com.zeroy.huamei.hospital.patient.dto;

import com.zeroy.huamei.hospital.patient.validateGroup.RegisterGroup;
import com.zeroy.huamei.hospital.patient.validateGroup.UpdatePwdGroup;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class PatientRegisterDTO {
    @NotBlank(message = "code不可为空", groups = RegisterGroup.class)
    private String code;
    @NotNull(message = "iv不可为空", groups = RegisterGroup.class)
    private String iv;
    @NotBlank(message = "encryptedData不可为空", groups = RegisterGroup.class)
    private String encryptedData;
    @NotBlank(message = "phone不可为空", groups = {RegisterGroup.class, UpdatePwdGroup.class})
    private String phone;
    @NotBlank(message = "password不可为空", groups = {RegisterGroup.class, UpdatePwdGroup.class})
    private String password;
    @NotBlank(message = "msgCode不可为空", groups = {RegisterGroup.class, UpdatePwdGroup.class})
    private String msgCode;
    @NotBlank(message = "wechatId不可为空", groups = {RegisterGroup.class, UpdatePwdGroup.class})
    private String wechatId;
}
