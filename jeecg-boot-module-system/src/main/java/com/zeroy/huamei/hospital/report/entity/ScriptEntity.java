package com.zeroy.huamei.hospital.report.entity;

import java.util.Date;

import org.jeecgframework.poi.excel.annotation.Excel;

import lombok.Data;

/**
 * 处方明细查询
 * @author zeroy
 *
 */
@Data
public class ScriptEntity {

	@Excel(name = "类型", width = 15)
	private String cfname;

	@Excel(name = "处方编码", width = 15)
	private String outpatientnumber;
	
	private String openuserid;
	private String personId;
	
	@Excel(name = "医生姓名", width = 15)
	private String userName;
	@Excel(name = "患者姓名", width = 15)
	private String name;

	@Excel(name = "患者性别", width = 15)
	private String sex;
	@Excel(name = "缴费状态", width = 15, dicCode = "m_type")
	private String mStatus;

	@Excel(name = "缴费金额", width = 15)
	private String jyje;
	
	@Excel(name = "缴费时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
	private Date jysj; 
	@Excel(name = "处方来源", width = 15, dicCode = "pre_source")
	private String prescriptionSource;
}
