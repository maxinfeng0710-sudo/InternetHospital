package com.zeroy.huamei.hospital.zeroyUserinfo.entity;

import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
public class LoginUserHelper {
    // 手机号
    @NotEmpty(message = "手机号不可为空")
    private String phone;
    // 密码
    @NotEmpty(message = "密码不可为空")
    private String pwd;
    //// 排班
    //@NotNull(message = "排班不可为空")
    //private Integer schedule;
    // 机构编码
    @NotEmpty(message = "机构编码不可为空")
    private String sysOrgCode;

    private String userId;

    // 微信授权码
    @NotEmpty(message = "微信授权码不可为空")
    private String openId;

    @NotEmpty(message = "验证码key")
    private String checkKey;

    @NotEmpty(message = "验证码不可为空")
    private String vcode;
}
