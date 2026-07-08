package com.zeroy.huamei.hospital.medicationReminder.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.medicationReminder.dto.MedicationReminderTimeDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @Description: 用药提醒时间设置
 * @Date:   2024-01-15
 */
@Data
@TableName("medication_reminder_time")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="medication_reminder_time对象", description="用药提醒时间设置")
public class MedicationReminderTime implements Serializable {
    private static final long serialVersionUID = 1L;

	@TableId(type = IdType.AUTO)
	@ApiModelProperty(value = "ID")
	private Integer id;

	@ApiModelProperty(value = "提醒ID")
	private Integer reminderId;

	@ApiModelProperty(value = "时")
	private Integer hour;

	@ApiModelProperty(value = "分")
	private Integer minute;

	public MedicationReminderTime(){}

	public MedicationReminderTime(MedicationReminderTimeDTO dto, Integer reminderId){
		this.hour = dto.getHour();
		this.minute = dto.getMinute();
		this.reminderId = reminderId;
	}

}
