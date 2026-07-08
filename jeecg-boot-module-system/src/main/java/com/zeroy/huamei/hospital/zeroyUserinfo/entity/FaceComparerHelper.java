package com.zeroy.huamei.hospital.zeroyUserinfo.entity;

import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
public class FaceComparerHelper {

    // 医生图片
    @NotEmpty(message = "医生图片不可为空")
    private String doctorUrl;

    @NotEmpty(message = "医生电话号不可为空")
    private String phone;

}
