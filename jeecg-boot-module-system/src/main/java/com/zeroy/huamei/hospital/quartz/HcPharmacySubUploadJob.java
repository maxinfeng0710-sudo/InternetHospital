package com.zeroy.huamei.hospital.quartz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBaseService;
import com.zeroy.huamei.hospital.pharmacy.entity.PharmacySub;
import com.zeroy.huamei.hospital.pharmacy.service.IPharmacySubService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 子药房上传监管定时任务
 *
 * @author lty
 */
@Slf4j
@Component("hcPharmacySubUploadJob")
@AllArgsConstructor
public class HcPharmacySubUploadJob {

    private final IPharmacySubService pharmacySubService;
    private final HealthCommissionBaseService healthCommissionBaseService;

    /**
     * 定时任务上传子药房到监管接口，每天凌晨3点
     */
    @Scheduled(cron = "0 0 3 * * ? ")
    public void pharmacySubUploadToHc() {
        log.info("pharmacySubUploadToHc开始执行");
        List<PharmacySub> list = pharmacySubService.list(
                new LambdaQueryWrapper<PharmacySub>()
                        .eq(PharmacySub::getIsUpload, false)
        );
        for (PharmacySub pharmacySub : list) {
            boolean back = healthCommissionBaseService.uploadDistributionEnterprises(pharmacySub);
            if (back) {
                pharmacySub.setIsUpload(true);
            } else {
                log.error("子药房备案失败");
            }
        }
        pharmacySubService.updateBatchById(list);
    }

}
