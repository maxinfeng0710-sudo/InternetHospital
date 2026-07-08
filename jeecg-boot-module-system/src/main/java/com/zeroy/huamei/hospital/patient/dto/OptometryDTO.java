package com.zeroy.huamei.hospital.patient.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author MXF
 * @date 2023/12/26
 */
@Data
public class OptometryDTO {
    @NotBlank(message = "title不可为空！")
    private String title;
    @NotBlank(message = "openId不可为空！")
    private String openId;
}
