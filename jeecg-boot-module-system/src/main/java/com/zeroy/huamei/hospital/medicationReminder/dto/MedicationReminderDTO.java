package com.zeroy.huamei.hospital.medicationReminder.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.medicationReminder.entity.MedicationReminder;
import com.zeroy.huamei.hospital.medicationReminder.entity.MedicationReminderTime;
import com.zeroy.huamei.hospital.medicationReminder.validateGroup.AddGroup;
import com.zeroy.huamei.hospital.medicationReminder.validateGroup.UpdateGroup;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class MedicationReminderDTO {
    @NotNull(message = "id不可为空", groups = {UpdateGroup.class})
    private Integer id;

    // 提醒类型：1-一天多次；2-间隔N天
    @NotNull(message = "remindType不可为空", groups = {AddGroup.class, UpdateGroup.class})
    private Integer remindType;

    // 间隔天数：0则每日提醒
    private Integer intervalDay;

    // 首次提醒日期
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    private Date firstRemindDay;

    // 提醒时间
    private List<MedicationReminderTimeDTO> times;

    // 药品名称
    @NotEmpty(message = "medicalName不可为空", groups = {AddGroup.class, UpdateGroup.class})
    private String medicalName;

    // 剂量
    @NotNull(message = "dosage不可为空", groups = {AddGroup.class, UpdateGroup.class})
    private String dosage;

    // 剂量单位
    @NotNull(message = "dosageUnit不可为空", groups = {AddGroup.class, UpdateGroup.class})
    private String dosageUnit;

    private String thirdPartyId;

    public MedicationReminderDTO(){}

    public MedicationReminderDTO(MedicationReminder reminder, List<MedicationReminderTime> times){
        this.id = reminder.getId();
        this.remindType = reminder.getRemindType();
        this.intervalDay = reminder.getIntervalDay();
        this.firstRemindDay = reminder.getFirstRemindDay();
        this.medicalName = reminder.getMedicalName();
        this.dosage = reminder.getDosage();
        this.dosageUnit = reminder.getDosageUnit();
        this.times = times.stream().map(MedicationReminderTimeDTO::new).collect(Collectors.toList());
    }
}
