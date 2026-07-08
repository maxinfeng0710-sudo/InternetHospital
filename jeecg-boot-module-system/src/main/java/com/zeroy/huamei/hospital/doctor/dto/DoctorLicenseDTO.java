package com.zeroy.huamei.hospital.doctor.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class DoctorLicenseDTO {

    //************************
    //zeroyUserinfo表主键ID
    private String zeroyUserinfoId;

    @ApiModelProperty(value = "头像")
    private String avatarNew;
    @ApiModelProperty(value = "简介")
    private String briefIntroduction;
    @ApiModelProperty(value = "资格证书编号")
    private String certNumber;
    @ApiModelProperty(value = "createBy")
    private String createBy;
    /**
     * 派单状态：1-在线；0-离线
     */
    private Integer dispatchesStatus;
    /**人脸：1-开启；0-关闭*/
    private Integer faceCompare;

    @ApiModelProperty(value = "医生ID")
    private Long zeroyDoctorId;

    @ApiModelProperty(value = "图文费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal imageFee;

    @ApiModelProperty(value = "是否推荐")
    private Boolean isRecommend;

    /**
     * 登录状态：1-在线；0-离线
     */
    private Integer loginStatus;
/*    @ApiModelProperty(value = "姓名")
    private String name;*/
    @ApiModelProperty(value = "openId")
    private String openId;
    @ApiModelProperty(value = "执业证书发证日期")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private java.util.Date operatingTime;
    @ApiModelProperty(value = "电话费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal phoneFee;
    @ApiModelProperty(value = "医疗责任险到期日期")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private java.util.Date policyEndDate;
    @ApiModelProperty(value = "互联网医疗人员医疗责任险凭证 保单号")
    private String policyNo;
    @ApiModelProperty(value = "医疗责任险生效日期")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private java.util.Date policyStartDate;
    @ApiModelProperty(value = "职称")
    private String professionalTitle;
    @ApiModelProperty(value = "接诊时段")
    private String scgedule;
    /**
     * 排班顺序
     */
    private Integer schedule;
    @ApiModelProperty(value = "手写签名图")
    private String seaImg;
    @ApiModelProperty(value = "擅长")
    private String specialty;
    @ApiModelProperty(value = "sysOrgCode")
    private String sysOrgCode;
    @ApiModelProperty(value = "updateBy")
    private String updateBy;
    @ApiModelProperty(value = "updateTime")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private java.util.Date updateTime;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long userId;
    @ApiModelProperty(value = "视频费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal videoFee;
    @ApiModelProperty(value = "执业证书编号")
    private String workNumber;

    private List<String> channel;


    //****************************************************
    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不可为空！")
    private String idCard;

    @NotBlank(message = "是否备案不可为空！")
    private Boolean isBackUp;

    @NotBlank(message = "是否有效不可为空！")
    private Boolean isEnabled;

    @NotBlank(message = "是否全科医生不可为空！")
    private Boolean isGp;

    @NotBlank(message = "启用电话不可为空！")
    private Boolean isOpenPhone;

    @NotBlank(message = "开启电话通知不可为空！")
    private Boolean isOpenTelephoneReminder;

    @NotBlank(message = "启用视频不可为空！")
    private Boolean isOpenVideo;

    @NotBlank(message = "是否展示不可为空！")
    private Boolean isShow;

    @NotBlank(message = "是否开启眼科审核权限不可为空！")
    private Boolean isOphthalmologyJurisdiction;

    /**
     * 电话通知时间范围
     */
    private Integer telephoneReminderBeginMinute;
    private Integer telephoneReminderBeginHour;
    private Integer telephoneReminderEndMinute;
    private Integer telephoneReminderEndHour;

    //****************************************************



    /**
     * 手机号
     */
    @NotBlank(message = "手机号不可为空！")
    @Size(max = 11, min = 11, message = "请填写正确的手机号")
    private String telephone;

    /**
     * 头像对应图片ID
     */
    //@NotNull(message = "头像不可为空！")
   // private DoctorRegisterFileDTO avatar;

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
   // @NotNull(message = "专业方向不可为空！")
    private Long organizationId;


   // @NotNull(message = "身份证背面图不可为空！")
    private DoctorRegisterFileDTO idCardBack;

    //@NotNull(message = "身份证正面图不可为空！")
    private DoctorRegisterFileDTO idCardFront;

   // @NotNull(message = "执业证不可为空！")
    private List<DoctorRegisterFileDTO> professionalCertificate;

   // @NotNull(message = "资格证不可为空！")
    private List<DoctorRegisterFileDTO> qualificationCertificate;

   // @NotNull(message = "职称证不可为空！")
    private List<DoctorRegisterFileDTO> titleCertificate;

   // @NotNull(message = "手写签名照不可为空！")
    private List<DoctorRegisterFileDTO> signature;

    /**
     * 姓名
     */
    @NotBlank(message = "姓名不可为空！")
    private String name;


    /**
     * 启用图文
     */
    @ApiModelProperty(value = "图文咨询")
    private Boolean isOpenGraphic;


    /**
     * 短信提醒
     */
    @ApiModelProperty(value = "短信提醒")
    private Boolean smsAlerts;

    /**
     * 标签
     */
    @ApiModelProperty(value = "标签")
    private String label;



    //重复字段
    /**
     * 身份证号
     */
    private String idCardNumber;
}
