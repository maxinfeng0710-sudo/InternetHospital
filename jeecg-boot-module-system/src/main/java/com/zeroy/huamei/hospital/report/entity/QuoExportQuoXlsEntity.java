package com.zeroy.huamei.hospital.report.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;

/**
 * 问诊明细导出
 * @author zeroy
 *
 */
@Data
public class QuoExportQuoXlsEntity {

	// 问诊ID
	@JsonSerialize(using = ToStringSerializer.class)
	@Excel(name = "ID", width = 15, orderNum = "1")
	private Long id;

	// 问诊时间
	@Excel(name = "就诊时间", width = 20, format = "yyyy-MM-dd HH:mm:ss", orderNum = "2")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	private Date interrogationTime;

	@Excel(name = "接诊时间", width = 20, format = "yyyy-MM-dd HH:mm:ss", orderNum = "3")
	private Date receiveTime;

	// 就诊人姓名
	@Excel(name = "患者姓名", width = 15, orderNum = "4")
	private String patientName;

	// 医生姓名
	@Excel(name = "医生姓名", width = 15, orderNum = "5")
	private String userName;

	@Excel(name = "患者性别", width = 15, orderNum = "6")
	private String patientSex;

	// 支付状态
	@Excel(name = "支付状态", width = 15, orderNum = "7", dicCode = "m_type")
	private String mType;

	@Excel(name = "问诊状态", width = 15, orderNum = "8", dicCode = "interrogation_state")
	private Integer interrogationState;

	// 问诊类型
	@Excel(name = "问诊类型", width = 15, orderNum = "9", dicCode = "inter_type")
	private String interrogationType;

	// 来源：98-华美业务系统；99-浩瀚众康；103-暖哇；104-中建；
	@Excel(name = "问诊渠道", width = 15, orderNum = "10", dicCode = "channel")
	private String source;

	// 总金额
	@Excel(name = "金额", width = 15, orderNum = "11")
	private String interrogationPrice;

}
