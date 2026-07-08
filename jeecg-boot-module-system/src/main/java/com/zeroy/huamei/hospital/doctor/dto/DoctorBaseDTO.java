package com.zeroy.huamei.hospital.doctor.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

@Data
public class DoctorBaseDTO {

    /**
     * 微信open_id
     */
    @NotBlank(message = "openId不可为空！")
    private String openId;

    /**
     * 手机号
     */
    @NotBlank(message = "手机号不可为空！")
    @Size(max = 11, min = 11, message = "请填写正确的手机号")
    private String phone;

    /**
     * 头像对应图片ID
     */
    @NotNull(message = "头像不可为空！")
    private DoctorRegisterFileDTO avatar;

    /**
     * 医院
     */
    @NotBlank(message = "医院不可为空！")
    @Size(max = 20, message = "请填写正确的医院")
    private String hospital;

    /**
     * 行政科室
     */
    @NotBlank(message = "行政科室不可为空！")
    @Size(max = 20, message = "请填写正确的行政科室")
    private String department;

    /**
     * 职称
     */
    @NotBlank(message = "职称不可为空！")
    private String title;

    /**
     * 专业方向——对应后台维护的科室ID
     */
    @NotNull(message = "专业方向不可为空！")
    private Long organizationId;

}
