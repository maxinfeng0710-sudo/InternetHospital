package com.zeroy.huamei.hospital.zeroyDoctor.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.doctor.vo.DoctorRegisterPageVO;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Description: 医生信息
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Data
public class ZeroyDoctorListVO extends ZeroyDoctor implements Serializable {
    private static final long serialVersionUID = 1L;

    private String userPwd;

    // 机构ID
    @JsonSerialize(using = ToStringSerializer.class)
    private Long organizationId;
    // 身份证
    private String idCard;
    // 性别
    private String sex;
    // 年龄
    private Integer age;
    //是否备案
    private Boolean isBackUp;
    //电话
    private String telephone;

    //审核状态
    private Integer state;

    @ApiModelProperty(value = "是否全科医生")
    private Boolean isGp;

    //科室中文
    private String department;

    /**
     * 拒绝原因
     */
    private String reasonRejection;

    /**
     * 拒绝原因时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reasonRejectionDate;

    //拓展图片数据
    private DoctorRegisterPageVO doctorRegister;

    private String userinfoId;
    //类别
    private Integer userType;

    private Boolean isEnabled;


    @ApiModelProperty(value = "登录时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date loginTime;

    @ApiModelProperty(value = "退出时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date logoutTime;

    /**
     * 启用视频
     */
    @ApiModelProperty(value = "启用视频")
    private Boolean isOpenVideo;
    /**
     * 启用电话
     */
    @ApiModelProperty(value = "启用电话")
    private Boolean isOpenPhone;

    @ApiModelProperty(value = "是否开启眼科审核权限")
    private Boolean isOphthalmologyJurisdiction;

    @ApiModelProperty(value = "是否展示")
    private Boolean isShow;

    @ApiModelProperty(value = "医院")
    private String hospital;

    private List<String> channel;

    /**
     * 是否开启电话通知
     */
    private Boolean isOpenTelephoneReminder;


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
    private List<String> label;

    @ApiModelProperty(value = "标签")
    private String labels;


    /**
     * 特殊ID ，审核通过用
     */
    @ApiModelProperty(value = "特殊ID ，审核通过用")
    private String doctorRegisterId;


    /**
     * 电话通知时间范围
     */
    private Integer telephoneReminderBeginMinute;
    private Integer telephoneReminderBeginHour;
    private Integer telephoneReminderEndMinute;
    private Integer telephoneReminderEndHour;


    //更改人 1是医生
    private String type;
}
