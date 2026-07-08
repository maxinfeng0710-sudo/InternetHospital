package com.zeroy.huamei.hospital.medicationReminder.entity;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.medicationReminder.dto.MedicationReminderDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 用药提醒
 * @Date:   2024-01-15
 */
@Data
@TableName("medication_reminder")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="medication_reminder对象", description="用药提醒")
public class MedicationReminder implements Serializable {
    private static final long serialVersionUID = 1L;

	@TableId(type = IdType.AUTO)
    @ApiModelProperty(value = "ID")
    private Integer id;

	@ApiModelProperty(value = "提醒类型：1-一天多次；2-间隔N天")
	private Integer remindType;

	@ApiModelProperty(value = "间隔天数：0则每日提醒")
	private Integer intervalDay;

	@ApiModelProperty(value = "首次提醒日期")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
	@DateTimeFormat(pattern="yyyy-MM-dd")
	private Date firstRemindDay;

	@ApiModelProperty(value = "药品名称")
	private String medicalName;

	@ApiModelProperty(value = "剂量")
	private String dosage;

	@ApiModelProperty(value = "剂量单位")
	private String dosageUnit;

	@ApiModelProperty(value = "患者ID")
	@JsonSerialize(using = ToStringSerializer.class)
	private Long personId;

	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "createTime")
    private Date createTime;

	private String thirdPartyId;

	public MedicationReminder(){}

	public MedicationReminder(MedicationReminderDTO dto, Long personId){
		this.id = dto.getId();
		this.remindType = dto.getRemindType();
		this.intervalDay = dto.getIntervalDay();
		if (this.intervalDay == null) {
			this.intervalDay = 0;
		}
		this.firstRemindDay = dto.getFirstRemindDay();
		if (this.firstRemindDay == null) {
			this.firstRemindDay = DateUtil.beginOfDay(new Date());
		} else {
			this.firstRemindDay = DateUtil.beginOfDay(this.firstRemindDay);
		}
		this.medicalName = dto.getMedicalName();
		this.dosage = dto.getDosage();
		this.dosageUnit = dto.getDosageUnit();
		this.personId = personId;
		this.thirdPartyId = dto.getThirdPartyId();
		this.createTime = new Date();
	}

}
