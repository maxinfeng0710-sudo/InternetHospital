package com.zeroy.huamei.hospital.quartz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.common.ChuanglanUtil;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.zeroyDoctor.service.IDoctorService;
import com.zeroy.huamei.hospital.zeroyUserinfo.entity.ZeroyUserinfo;
import com.zeroy.huamei.hospital.zeroyUserinfo.service.IZeroyUserinfoService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 定时推送消息 - 生成未提交的处方5分钟后仍未提交成功，通知医生
 *
 * @author lty
 */
@Slf4j
@Component("prescriptionNotSubmittedJob")
@AllArgsConstructor
public class PrescriptionNotSubmittedJob {

    private final IPrescriptionService prescriptionService;
    private final IDoctorService zeroyDoctorService;
    private final IZeroyUserinfoService zeroyUserinfoService;

    /**
     * 定时推送消息 - 生成未提交的处方5分钟后仍未提交成功，通知医生
     */
    @Scheduled(cron = "0 */5 * * * *")
    public void prescriptionNotSubmitted() {
        log.info("prescriptionNotSubmitted开始执行");
        List<Prescription> list = prescriptionService.list(
                new LambdaQueryWrapper<Prescription>()
                        .eq(Prescription::getStatus, ConstantUtil.PRESCRIPTION_STATUS_WAIT)
                        .isNull(Prescription::getSendStatue)
        );
        Date today = getStartOfDay();
        for (Prescription prescription : list) {
            Date lastUpdateTime = prescription.getUpdateTime();
            if (lastUpdateTime.after(today)) {
                long timeSinceUpdate = System.currentTimeMillis() - lastUpdateTime.getTime();
                long minutesSinceUpdate = TimeUnit.MILLISECONDS.toMinutes(timeSinceUpdate);
                if (minutesSinceUpdate >= 5) {
                    log.info("生成未提交的处方5分钟后仍未提交成功，通知医生");
                    ZeroyUserinfo zeroyDoctor = zeroyUserinfoService.getById(zeroyDoctorService.getById(prescription.getOpenDoctorId()).getUserId());
                    ChuanglanUtil.sendSMSByPhone("您有处方未提交成功，请点击【浩瀚众康医生端首页-处方记录-重新编辑】重新提交，若无需继续提交请忽略。", zeroyDoctor.getTelephoneDesEncrypt());
                    prescription.setSendStatue(ConstantUtil.PRESCRIPTION_SEND_STATUE_1);
                    prescriptionService.updateById(prescription);
                }
            }
        }
    }

    private  Date getStartOfDay() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }


}
