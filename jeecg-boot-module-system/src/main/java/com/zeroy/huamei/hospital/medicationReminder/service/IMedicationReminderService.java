package com.zeroy.huamei.hospital.medicationReminder.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.medicationReminder.dto.MedicationReminderDTO;
import com.zeroy.huamei.hospital.medicationReminder.entity.MedicationReminder;
import com.zeroy.huamei.hospital.medicationReminder.vo.MedicationReminderVO;

import java.util.List;

public interface IMedicationReminderService extends IService<MedicationReminder> {

    void add(MedicationReminderDTO dto, Long personId);

    void edit(MedicationReminderDTO dto, Long personId);

    MedicationReminderDTO queryById(Integer reminderId, Long personId);

    List<MedicationReminderVO> listByPersonId(Long personId);
}
