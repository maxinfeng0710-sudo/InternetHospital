package com.zeroy.huamei.hospital.zeroyDoctor.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecg.common.aspect.annotation.Dict;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description: 医生数据导入
 * @Author: zeroy-cloud
 * @Date:   2025-07-30
 * @Version: V1.0
 */
@Data
@TableName("zeroy_doctor_export_xls")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="zeroy_doctor_export_xls对象", description="医生数据导入")
public class DoctorExportXls implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
	@Excel(name = "id", width = 15)
    @ApiModelProperty(value = "id")
    private String id;

    /**批次号*/
    @Excel(name = "批次号", width = 15)
    @ApiModelProperty(value = "批次号")
    private String diagId;

	/**人员类型*/
	@Excel(name = "人员类型", width = 15)
    @ApiModelProperty(value = "人员类型")
    private String userType;

    /**手机号码*/
    @Excel(name = "手机号码", width = 15)
    @ApiModelProperty(value = "手机号码")
    private String telephone;

    /**资格证书编号*/
    @Excel(name = "资格证书编号", width = 15)
    @ApiModelProperty(value = "资格证书编号")
    private String certNumber;

    /**执业证书编号（医师必填，药师非必填）*/
    @Excel(name = "执业证书编号（医师必填，药师非必填）", width = 15)
    @ApiModelProperty(value = "执业证书编号（医师必填，药师非必填）")
    private String workNumber;

    /**姓名*/
    @Excel(name = "姓名", width = 15)
    @ApiModelProperty(value = "姓名")
    private String name;

    /**科室-中文需要转换*/
    @Excel(name = "科室", width = 15)
    @ApiModelProperty(value = "科室")
    private String department;

    /**身份证号码*/
    @Excel(name = "身份证号码", width = 15)
    @ApiModelProperty(value = "身份证号码")
    private String idCard;

    /**主要执业机构（医师必填，药师非必填）*/
    @Excel(name = "主要执业机构（医师必填，药师非必填）", width = 15)
    @ApiModelProperty(value = "主要执业机构（医师必填，药师非必填）")
    private String hospital;

    /**资格证书颁发日期*/
    @Excel(name = "资格证书颁发日期", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "资格证书颁发日期")
    private java.util.Date operatingTime;

    /**医责险保单号（医师必填，药师非必填）*/
    @Excel(name = "医责险保单号（医师必填，药师非必填）", width = 15)
    @ApiModelProperty(value = "医责险保单号（医师必填，药师非必填）")
    private String policyNo;


    /**保单时效生效日期（医师必填，药师非必填）*/
    @Excel(name = "保单时效生效日期（医师必填，药师非必填）", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "保单时效生效日期（医师必填，药师非必填）")
    private java.util.Date policyStartDate;

    /**保单时效到期日期（医师必填，药师非必填）*/
    @Excel(name = "保单时效到期日期（医师必填，药师非必填）", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "保单时效到期日期（医师必填，药师非必填）")
    private java.util.Date policyEndDate;

    /**职称*/
    @Excel(name = "职称", width = 15, dicCode = "doctor_title")
    @ApiModelProperty(value = "职称")
    private String professionalTitle;

    /**是否开启短信提醒*/
    @Excel(name = "是否开启短信提醒", width = 15)
    @ApiModelProperty(value = "是否开启短信提醒")
    private String smsAlerts;

    /**是否开启电话提醒*/
    @Excel(name = "是否开启电话提醒", width = 15)
    @ApiModelProperty(value = "是否开启电话提醒")
    private String isOpenTelephoneReminder;

    /**
     * 电话通知时间范围
     */
    /**是否开启电话提醒*/
    @Excel(name = "开始电话提醒-分钟", width = 15)
    @ApiModelProperty(value = "开始电话提醒-分钟")
    private Integer telephoneReminderBeginMinute;
    @Excel(name = "开始电话提醒-小时", width = 15)
    @ApiModelProperty(value = "开始电话提醒-小时")
    private Integer telephoneReminderBeginHour;
    @Excel(name = "结束电话提醒-分钟", width = 15)
    @ApiModelProperty(value = "结束电话提醒-分钟")
    private Integer telephoneReminderEndMinute;
    @Excel(name = "结束电话提醒-小时", width = 15)
    @ApiModelProperty(value = "结束电话提醒-小时")
    private Integer telephoneReminderEndHour;

    @Excel(name = "是否为抢单制", width = 15)
    @ApiModelProperty(value = "是否为抢单制")
    private String isGp;

    @Excel(name = "是否开启图文咨询", width = 15)
    @ApiModelProperty(value = "是否开启图文咨询")
    private String isOpenGraphic;

    @Excel(name = "图文咨询价格（开启咨询后必填）", width = 15)
    @ApiModelProperty(value = "图文咨询价格（开启咨询后必填）")
    @JsonSerialize(using = ToStringSerializer.class)
    private String imageFee;

    @Excel(name = "是否开启电话咨询", width = 15)
    @ApiModelProperty(value = "是否开启电话咨询")
    private String isOpenPhone;

    @Excel(name = "电话咨询价格（开启咨询后必填）", width = 15)
    @ApiModelProperty(value = "电话咨询价格（开启咨询后必填）")
    @JsonSerialize(using = ToStringSerializer.class)
    private String phoneFee;

    @Excel(name = "是否开启视频咨询", width = 15)
    @ApiModelProperty(value = "是否开启视频咨询")
    private String isOpenVideo;

    @Excel(name = "视频咨询价格（开启咨询后必填）", width = 15)
    @ApiModelProperty(value = "视频咨询价格（开启咨询后必填）")
    @JsonSerialize(using = ToStringSerializer.class)
    private String videoFee;

    @Excel(name = "标签", width = 15)
    @ApiModelProperty(value = "标签")
    private String labels;

    @ApiModelProperty(value = "是否触发（1发送 0未发送）")
    private String sendStatue;

    @ApiModelProperty(value = "执行成功状态（1成功 0失败）")
    private String statue;

    @Excel(name = "失败原因", width = 15)
    @ApiModelProperty(value = "失败原因")
    private String reasonFailure;


    /**
     * 创建时间
     */
    @Excel(name = "创建时间", width = 25, exportFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

}
