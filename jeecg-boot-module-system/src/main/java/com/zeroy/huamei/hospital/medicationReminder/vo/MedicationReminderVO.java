package com.zeroy.huamei.hospital.medicationReminder.vo;

import com.zeroy.huamei.hospital.medicationReminder.entity.MedicationReminder;
import lombok.Data;

@Data
public class MedicationReminderVO {
    private Integer id;

    // 药品名
    private String medicalName;

    // 剂量
    private String dosage;

    // 使用频率
    private String useFrequency;

    public MedicationReminderVO(){}

    public MedicationReminderVO(MedicationReminder reminder, Integer times){
        this.id = reminder.getId();
        this.medicalName = reminder.getMedicalName();
        this.dosage = "每次" + reminder.getDosage() + reminder.getDosageUnit();
        if (reminder.getIntervalDay() > 0) {
            this.useFrequency = "每隔" + reminder.getIntervalDay() + "天";
        } else {
            this.useFrequency = "每天" + times + "次";
        }
    }

}
