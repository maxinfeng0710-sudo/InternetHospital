package com.zeroy.huamei.hospital.rpc.shangHaiCA.dto;

import lombok.Data;

@Data
public class UserRegisterDTO {
    //移动安全认证系统分配的应用ID
    private  String appId;
    //用户标识，用于关联应用系统的用户身份
    private  String id;
    //用户名称（需URLEncoder(utf-8)编码） 是
    private  String userName ;
    //用户证件类型，取值{1|2|3|4|5}
    //1：身份证号码
    //2：港澳台身份证
    //3：国内/国外护照
    //4：军官证
    //5：回乡证
    private  String idNoType ;
    //用户证件号（具有唯一性）
    private  String idNo ;
    //手机号码（具有唯一性） 是
    private  String telephone ;
    //电子邮箱
    private  String email ;
    //是否设置用户登录截止时间：1:是, 2:否 否
    private  String isCheckTime ;
    //登录截止时间，时间格式：yyyy-MM-dd 否
    private  String loginCheckTime ;
    //用户状态，1：启用，2：停用
    private  String status  ;

}
