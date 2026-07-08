package com.zeroy.huamei.hospital.medicationReminder.dto;

import com.zeroy.huamei.hospital.medicationReminder.entity.MedicationReminderTime;
import lombok.Data;

@Data
public class MedicationReminderTimeDTO {
    private Integer hour;
    private Integer minute;

    public MedicationReminderTimeDTO(){}

    public MedicationReminderTimeDTO(MedicationReminderTime time){
        this.hour = time.getHour();
        this.minute = time.getMinute();
    }
}
