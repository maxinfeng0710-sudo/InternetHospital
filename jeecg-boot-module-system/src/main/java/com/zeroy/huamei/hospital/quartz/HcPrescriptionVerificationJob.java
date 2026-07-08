package com.zeroy.huamei.hospital.quartz;

import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBusinessService;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 收货后处方自动核销任务
 *
 * @author lty
 */
@Slf4j
@Component("HcPrescriptionVerificationJob")
@AllArgsConstructor
public class HcPrescriptionVerificationJob {

    private final IPrescriptionService prescriptionService;
    private final HealthCommissionBusinessService healthCommissionBusinessService;

    /**
     * 收货后处方自动核销，每天凌晨2点
     */
    @Scheduled(cron = "0 0 2 * * ? ")
    public void prescriptionVerification() {
        log.info("prescriptionVerification开始执行");
        List<Prescription> list = prescriptionService.listMedicalReceiveAndNotVerification();
        log.info("prescriptionVerification数量：" + list.size());
        for (Prescription prescription : list) {
            boolean back = healthCommissionBusinessService.uploadRecipeVerificationIndicators(prescription, ConstantUtil.PRESCRIPTION_DELIVERY_TYPE_PHARMACY_EXPRESS);
            if (back) {
                prescription.setHcStatus(ConstantUtil.PRESCRIPTION_HC_STATUS_VERIFICATION);
            } else {
                log.error("处方自动过期核销失败");
                log.error(prescription.toString());
            }
        }
        prescriptionService.updateBatchById(list);
        log.info("prescriptionVerification执行结束");

    }

}
