package com.zeroy.huamei.hospital.report.entity;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;

/**
 * 科室统计
 * @author DELL
 *
 */
@Data
public class QuoListEntity {

	@Excel(name = "科室", width = 15)
	private String organizationName;//科室名称
	private String organizationId;//科室ID
	@Excel(name = "医生科室", width = 15)
	private String userName;//医生姓名
	@Excel(name = "医生性别", width = 15, dicCode = "h_sex")
	private String userSex;//医生性别
	@Excel(name = "接诊数量", width = 15)
	private Integer doctorcout;//医生汇总
	@Excel(name = "接诊数量", width = 15)
	private Integer whf;//未回复
	@Excel(name = "接诊数量", width = 15)
	private Integer yhf;//已回复
	@Excel(name = "最长接诊", width = 15)
	private Integer maxjzsj;//最长接诊
	@Excel(name = "最短接诊", width = 15)
	private Integer minjzsj;//最短接诊
	@Excel(name = "平均接诊时长", width = 15)
	private Integer avgjzsj;//平均接诊时长
	
	private String beginTime;
	private String endTime;
	@JsonSerialize(using = ToStringSerializer.class)
	private Long hospitalId;
	
}
