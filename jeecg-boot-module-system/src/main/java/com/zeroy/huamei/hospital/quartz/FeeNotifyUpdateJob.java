package com.zeroy.huamei.hospital.quartz;

import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.order.service.HuameiOrderServiceImpl;
import com.zeroy.huamei.hospital.patient.service.WeChatPayService;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.quoteinterrogation.service.IQuoteInterrogationService;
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
public class FeeNotifyUpdateJob {

    private final HuameiOrderServiceImpl huameiOrderService;
    private final WeChatPayService weChatPayService;
    private final IPrescriptionService prescriptionService;
    private final IQuoteInterrogationService quoteInterrogationService;

    @Scheduled(cron = "0 0/5 * * * ? ")
    public void feeNotifyUpdate() {
        log.info("AIA定制服务费-定时任务触发");
        List<HuameiOrder> huameiOrders = huameiOrderService.huameiOrders();
        if (huameiOrders != null && !huameiOrders.isEmpty()) {
            // 当前时间
            long now = System.currentTimeMillis();
            for (HuameiOrder huameiOrder : huameiOrders) {
                Date feePayTime = huameiOrder.getFeePayTime();
                // 判断：支付时间 距离现在 是否超过 15 分钟
                if (feePayTime != null) {
                    long payTime = feePayTime.getTime();
                    // 15分钟 = 15 * 60 * 1000 = 900000 毫秒
                    boolean over15Min = (now - payTime) > 900000;
                    if (over15Min) {
                        log.info("订单【" + huameiOrder.getId() + "】已超过15分钟！");
                        weChatPayService.feeRefund(huameiOrder);
                    }
                }
            }
        }

    }
}
