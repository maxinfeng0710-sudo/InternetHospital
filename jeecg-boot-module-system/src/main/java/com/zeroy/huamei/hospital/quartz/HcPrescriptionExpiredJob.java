package com.zeroy.huamei.hospital.quartz;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.inter.service.HealthCommissionBusinessService;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.service.HuameiOrderServiceImpl;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemClient;
import com.zeroy.huamei.hospital.thirdParty.Channel;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 处方自动过期任务
 *
 * @author lty
 */
@Slf4j
@Component("HcPrescriptionExpiredJob")
@AllArgsConstructor
public class HcPrescriptionExpiredJob {

    private final IPrescriptionService prescriptionService;
    private final IQuoteInterrogationService quoteInterrogationService;
    private final HuameiOrderServiceImpl huameiOrderService;
    private final HealthCommissionBusinessService healthCommissionBusinessService;
    private final IBusinessSystemClient businessSystemClient;


    /**
     * 处方自动过期任务，每小时一次
     */
    @Scheduled(cron = "0 0 0/1 * * ? ")
    public void prescriptionExpired() {
        log.info("prescriptionExpired开始执行");

        // 1.复审完成且上报监管且未完成付款的，72小时过期
        List<Prescription> finishList = prescriptionService.list(
                new LambdaQueryWrapper<Prescription>()
                        .eq(Prescription::getStatus, ConstantUtil.PRESCRIPTION_STATUS_FINISH)       // 处方通过复审
                        .eq(Prescription::getOrderStatus, ConstantUtil.PRESCRIPTION_ORDER_STATUS_UNPAID)    // 未支付
        );

        for (Prescription prescription : finishList) {
            if (prescription.getReviewTime() == null || prescription.getReviewTime().getTime() > System.currentTimeMillis() - 1000 * 60 * 60 * 72) {
                continue;
            }
            prescription.setStatus(ConstantUtil.PRESCRIPTION_STATUS_EXPIRED);
            prescription.setOrderStatus(ConstantUtil.PRESCRIPTION_ORDER_STATUS_EXPIRE);

            QuoteInterrogation quoteInterrogation = quoteInterrogationService.getById(prescription.getInterrogationId());
            if (Channel.BIZ_SYS_GONG_YIN_AN_SHENG.equals(quoteInterrogation.getSource())) {
                // 回调工银
                businessSystemClient.gongYinAnSheng(quoteInterrogation.getThirdPartyId(), prescription);
            }

            // 如果已推送监管，则需要处方核销。如果没有推送监管，则不需要核销
            if (prescription.getHcStatus() == ConstantUtil.PRESCRIPTION_HC_STATUS_UPLOAD) {
                boolean back = healthCommissionBusinessService.uploadRecipeVerificationIndicators(prescription, ConstantUtil.PRESCRIPTION_DELIVERY_TYPE_EXPIRED);
                if (back) {
                    prescription.setHcStatus(ConstantUtil.PRESCRIPTION_HC_STATUS_VERIFICATION);
                } else {
                    log.error("处方自动过期核销失败");
                    log.error(prescription.toString());
                }
            }
            huameiOrderService.update(
                    new LambdaUpdateWrapper<HuameiOrder>()
                            .eq(HuameiOrder::getPrescriptionId, prescription.getId())
                            .set(HuameiOrder::getStatus, ConstantUtil.PRESCRIPTION_ORDER_STATUS_EXPIRE)
            );
        }
        prescriptionService.updateBatchById(finishList);
        log.info("prescriptionExpired执行结束");
    }

}
