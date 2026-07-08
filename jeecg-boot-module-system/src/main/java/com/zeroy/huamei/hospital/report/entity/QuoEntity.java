package com.zeroy.huamei.hospital.report.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.List;

/**
 * 问诊明细
 * @author zeroy
 *
 */
@Data
public class QuoEntity {

	// 问诊类型
	@Excel(name = "问诊类型", width = 15, orderNum = "6")
	private String interrogationType;

	private Integer interrogationState;
	// 医生姓名
	@Excel(name = "医生姓名", width = 15, orderNum = "3")
	private String userName;//医生姓名
	// 就诊人姓名
	@Excel(name = "患者姓名", width = 15, orderNum = "2")
	private String patientName;

	@JsonIgnore
	private String patientIdCard;

	@Excel(name = "患者性别", width = 15, orderNum = "4")
	private String patientSex;
	// 问诊开始时间
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	private Date interrogationTimeBegin; //问诊时间
	// 问诊结束时间
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	private Date interrogationTimeEnd; //问诊时间
	// 问诊时间
	@Excel(name = "就诊时间", width = 20, format = "yyyy-MM-dd HH:mm:ss", orderNum = "1")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	private Date interrogationTime;

	private Date receiveTime;

	// 总金额
	@Excel(name = "金额", width = 15, orderNum = "7")
	private String interrogationPrice;
	// 支付状态
	@Excel(name = "支付状态", width = 15, orderNum = "5")
	private String mType;
	// 医生ID
	private String doctorId;
	// 科室ID
	private String organizationId;
	// 问诊ID
	@JsonSerialize(using = ToStringSerializer.class)
	private Long id;
	// 服务类型
	private String serviceType;
	@JsonSerialize(using = ToStringSerializer.class)
	private Long hospitalId;

	// 来源：98-华美业务系统；99-浩瀚众康；103-暖哇；104-中建；
	private String source;

	private List<Prescription> prescriptions;

}
