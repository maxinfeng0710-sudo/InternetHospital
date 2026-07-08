package com.zeroy.huamei.hospital.medicationReminder.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.medicationReminder.dto.MedicationReminderTimeDTO;
import com.zeroy.huamei.hospital.medicationReminder.entity.MedicationReminderTime;
import com.zeroy.huamei.hospital.medicationReminder.mapper.MedicationReminderTimeMapper;
import com.zeroy.huamei.hospital.medicationReminder.service.IMedicationReminderTimeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@DS("hmService")
public class MedicationReminderTimeServiceImpl extends ServiceImpl<MedicationReminderTimeMapper, MedicationReminderTime> implements IMedicationReminderTimeService {

    @Override
    public void deleteByReminderId(Integer reminderId) {
        this.remove(
                new LambdaQueryWrapper<MedicationReminderTime>()
                        .eq(MedicationReminderTime::getReminderId, reminderId)
        );
    }

    @Override
    public void save(List<MedicationReminderTimeDTO> times, Integer reminderId) {
        for (MedicationReminderTimeDTO time : times) {
            MedicationReminderTime medicationReminderTime = new MedicationReminderTime(time, reminderId);
            this.save(medicationReminderTime);
        }
    }

    @Override
    public List<MedicationReminderTime> listByReminderId(Integer reminderId) {
        return this.list(
                new LambdaQueryWrapper<MedicationReminderTime>()
                        .eq(MedicationReminderTime::getReminderId, reminderId)
        );
    }
}
