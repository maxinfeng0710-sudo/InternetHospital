package com.zeroy.huamei.hospital.quartz;

import cn.hutool.core.date.DateUtil;
import com.zeroy.huamei.common.wx.SubscribeType;
import com.zeroy.huamei.common.wx.WechatUtils;
import com.zeroy.huamei.hospital.medicationReminder.entity.MedicationReminder;
import com.zeroy.huamei.hospital.medicationReminder.entity.MedicationReminderTime;
import com.zeroy.huamei.hospital.medicationReminder.service.IMedicationReminderService;
import com.zeroy.huamei.hospital.medicationReminder.service.IMedicationReminderTimeService;
import com.zeroy.huamei.hospital.person.entity.Person;
import com.zeroy.huamei.hospital.person.service.IPersonService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

/**
 * 问诊状态更新定时任务
 * @author DELL
 *
 */
@Slf4j
@Component
@AllArgsConstructor
public class MedicationReminderJob {

    private final IMedicationReminderService medicationReminderService;
    private final IMedicationReminderTimeService medicationReminderTimeService;
    private final IPersonService personService;

    @Scheduled(cron = "0 0/15 * * * ? ")
    public void updateOverTimeEnd() {
        Date now = new Date();
        Integer hour = DateUtil.hour(now, true);
        Integer minute = DateUtil.minute(now);

        List<MedicationReminder> reminders = medicationReminderService.list();
        for (MedicationReminder reminder : reminders) {
            // 处理间隔N天处理的逻辑
            if (reminder.getIntervalDay() != 0) {
                long interval = DateUtil.betweenDay(reminder.getFirstRemindDay(), now, true);
                if (interval % (reminder.getIntervalDay() + 1)!= 0) {
                    continue;
                }
            }
            List<MedicationReminderTime> times = medicationReminderTimeService.listByReminderId(reminder.getId());

            // 判断时间有没有五分钟之内的，如果有，则执行推送
            for (MedicationReminderTime time : times) {
                if (time.getHour().equals(hour) && Math.abs(time.getMinute() - minute) < 5) {
                    // 推送消息
                    Person patient = personService.getById(reminder.getPersonId());
                    // 发送订阅消息给患者
                    WechatUtils.sendSubscribe(SubscribeType.REMINDER, patient.getWechatId(), "/pages-noshow/remind/remindList");
                    break;
                }
            }

        }

    }

}
