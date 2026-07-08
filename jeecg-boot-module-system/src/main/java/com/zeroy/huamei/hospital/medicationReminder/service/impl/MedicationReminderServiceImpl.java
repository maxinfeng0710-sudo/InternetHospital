package com.zeroy.huamei.hospital.medicationReminder.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.medicationReminder.dto.MedicationReminderDTO;
import com.zeroy.huamei.hospital.medicationReminder.entity.MedicationReminder;
import com.zeroy.huamei.hospital.medicationReminder.entity.MedicationReminderTime;
import com.zeroy.huamei.hospital.medicationReminder.mapper.MedicationReminderMapper;
import com.zeroy.huamei.hospital.medicationReminder.service.IMedicationReminderService;
import com.zeroy.huamei.hospital.medicationReminder.service.IMedicationReminderTimeService;
import com.zeroy.huamei.hospital.medicationReminder.vo.MedicationReminderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.ValidationException;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@DS("hmService")
public class MedicationReminderServiceImpl extends ServiceImpl<MedicationReminderMapper, MedicationReminder> implements IMedicationReminderService {

    private final IMedicationReminderTimeService medicationReminderTimeService;
    private final IBusinessSystemClient businessSystemClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(MedicationReminderDTO dto, Long personId) {
        MedicationReminder reminder = new MedicationReminder(dto, personId);
        this.save(reminder);
        medicationReminderTimeService.save(dto.getTimes(), reminder.getId());
        businessSystemClient.mingyaMedicationReminder(reminder, 1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void edit(MedicationReminderDTO dto, Long personId) {
        MedicationReminder old = this.getById(dto.getId());
        if (!old.getPersonId().equals(personId)) {
            throw new ValidationException("不可操作该数据！");
        }
        MedicationReminder reminder = new MedicationReminder(dto, personId);
        this.updateById(reminder);
        medicationReminderTimeService.deleteByReminderId(reminder.getId());
        medicationReminderTimeService.save(dto.getTimes(), reminder.getId());
    }

    @Override
    public MedicationReminderDTO queryById(Integer reminderId, Long personId) {
        MedicationReminder reminder = this.getById(reminderId);
        if (!reminder.getPersonId().equals(personId)) {
            throw new ValidationException("不可操作该数据！");
        }
        List<MedicationReminderTime> times = medicationReminderTimeService.listByReminderId(reminder.getId());
        return new MedicationReminderDTO(reminder, times);
    }

    @Override
    public List<MedicationReminderVO> listByPersonId(Long personId) {
        List<MedicationReminderVO> result = new ArrayList<>();
        List<MedicationReminder> reminders = this.list(
                new LambdaQueryWrapper<MedicationReminder>()
                        .eq(MedicationReminder::getPersonId, personId)
        );
        for (MedicationReminder reminder : reminders) {
            int times = medicationReminderTimeService.count(
                    new LambdaQueryWrapper<MedicationReminderTime>()
                            .eq(MedicationReminderTime::getReminderId, reminder.getId())
            );
            MedicationReminderVO vo = new MedicationReminderVO(reminder, times);
            result.add(vo);
        }
        return result;
    }
}
