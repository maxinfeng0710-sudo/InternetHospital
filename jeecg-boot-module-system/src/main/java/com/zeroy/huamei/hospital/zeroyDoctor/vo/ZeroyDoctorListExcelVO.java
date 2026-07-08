package com.zeroy.huamei.hospital.zeroyDoctor.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 医生信息
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Data
public class ZeroyDoctorListExcelVO implements Serializable {
    private static final long serialVersionUID = 1L;


    /**医生ID*/
    @Excel(name = "医生ID", width = 15)
    @ApiModelProperty(value = "医生ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**姓名*/
    @Excel(name = "姓名", width = 15)
    @ApiModelProperty(value = "姓名")
    private String name;


    @ApiModelProperty(value = "标签")
    @Excel(name = "标签", width = 15)
    private String labels;

    /**职称*/
    @Excel(name = "职称", width = 15, dicCode = "doctor_title")
    @Dict(dicCode = "doctor_title")
    @ApiModelProperty(value = "职称")
    private String professionalTitle;

    // 身份证
    @Excel(name = "身份证", width = 15)
    private String idCard;


    //是否备案
    @Dict(dicCode = "enabled")
    @Excel(name = "是否备案", width = 15, dicCode = "enabled")
    private Boolean isBackUp;

    @Dict(dicCode = "enabled")
    @Excel(name = "是否启用", width = 15, dicCode = "enabled")
    private Boolean isEnabled;

    //电话
    @Excel(name = "电话", width = 15)
    private String telephone;

    //审核状态
    @Dict(dicCode = "audit_status")
    @Excel(name = "审核状态", width = 15, dicCode = "audit_status")
    private Integer state;

    @ApiModelProperty(value = "是否全科医生")
    @Dict(dicCode = "enabled")
    @Excel(name = "是否全科医生", width = 15,dicCode = "enabled")
    private Boolean isGp;

    // 机构ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long organizationId;

    //科室中文
    @Excel(name = "科室", width = 15)
    private String department;

    /**
     * 拒绝原因
     */
    @Excel(name = "拒绝原因", width = 15)
    private String reasonRejection;

    /**
     * 拒绝原因时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "拒绝原因时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    private Date reasonRejectionDate;

    //类别
    @Dict(dicCode = "userinfo_type")
    @Excel(name = "类别", width = 15,dicCode = "userinfo_type")
    private Integer userType;

    @ApiModelProperty(value = "登录时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "登录时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    private Date loginTime;

    @ApiModelProperty(value = "退出时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "退出时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    private Date logoutTime;

    /**
     * 启用图文
     */
    @ApiModelProperty(value = "图文咨询")
    @Dict(dicCode = "enabled")
    @Excel(name = "启用图文", width = 15,dicCode = "enabled")
    private Boolean isOpenGraphic;

    /**
     * 启用视频
     */
    @ApiModelProperty(value = "启用视频")
    @Dict(dicCode = "enabled")
    @Excel(name = "启用视频", width = 15,dicCode = "enabled")
    private Boolean isOpenVideo;
    /**
     * 启用电话
     */
    @ApiModelProperty(value = "启用电话")
    @Dict(dicCode = "enabled")
    @Excel(name = "启用电话", width = 15,dicCode = "enabled")
    private Boolean isOpenPhone;

    /**图文费用*/
    @Excel(name = "图文费用", width = 15)
    @ApiModelProperty(value = "图文费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal imageFee;
    /**电话费用*/
    @Excel(name = "电话费用", width = 15)
    @ApiModelProperty(value = "电话费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal phoneFee;
    /**视频费用*/
    @Excel(name = "视频费用", width = 15)
    @ApiModelProperty(value = "视频费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal videoFee;

    @ApiModelProperty(value = "是否开启眼科审核权限")
    @Dict(dicCode = "enabled")
    @Excel(name = "是否开启眼科审核权限", width = 15,dicCode = "enabled")
    private Boolean isOphthalmologyJurisdiction;

    @ApiModelProperty(value = "医院")
    @Excel(name = "医院", width = 15)
    private String hospital;

    /**
     * 是否开启电话通知
     */
    @Dict(dicCode = "enabled")
    @Excel(name = "是否开启电话通知", width = 15,dicCode = "enabled")
    private Boolean isOpenTelephoneReminder;

    /**
     * 短信提醒
     */
    @ApiModelProperty(value = "短信提醒")
    @Dict(dicCode = "enabled")
    @Excel(name = "短信提醒", width = 15,dicCode = "enabled")
    private Boolean smsAlerts;

    /**简介*/
    @Excel(name = "简介", width = 15)
    @ApiModelProperty(value = "简介")
    private String briefIntroduction;
    /**擅长*/
    @Excel(name = "擅长", width = 15)
    @ApiModelProperty(value = "擅长")
    private String specialty;

    @Dict(dicCode = "enabled")
    @Excel(name = "是否推荐", width = 15,dicCode = "enabled")
    @ApiModelProperty(value = "是否推荐")
    private Boolean isRecommend;


    /**资格证书发证日期*/
    @Excel(name = "资格证书发证日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "资格证书发证日期")
    private java.util.Date operatingTime;

    /**头像*/
    @Excel(name = "头像", width = 15)
    @ApiModelProperty(value = "头像")
    private String avatar;

    /**资格证书编号*/
    @Excel(name = "资格证书编号", width = 15)
    @ApiModelProperty(value = "资格证书编号")
    private String certNumber;

    /**执业证书编号*/
    @Excel(name = "执业证书编号", width = 15)
    @ApiModelProperty(value = "执业证书编号")
    private String workNumber;


    @ApiModelProperty(value = "医责险保单号")
    private String policyNo;

    @Excel(name = "医责险生效时间", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "医责险生效时间")
    private java.util.Date policyStartDate;

    @Excel(name = "医责险失效时间", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "医责险失效时间")
    private java.util.Date policyEndDate;

    @Excel(name = "接诊渠道", width = 15)
    private String channel;

}
