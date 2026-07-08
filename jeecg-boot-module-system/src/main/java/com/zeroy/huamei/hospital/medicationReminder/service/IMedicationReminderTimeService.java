package com.zeroy.huamei.hospital.medicationReminder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.medicationReminder.dto.MedicationReminderTimeDTO;
import com.zeroy.huamei.hospital.medicationReminder.entity.MedicationReminderTime;

import java.util.List;

public interface IMedicationReminderTimeService extends IService<MedicationReminderTime> {

    void deleteByReminderId(Integer reminderId);

    void save(List<MedicationReminderTimeDTO> times, Integer reminderId);

    List<MedicationReminderTime> listByReminderId(Integer id);
}
