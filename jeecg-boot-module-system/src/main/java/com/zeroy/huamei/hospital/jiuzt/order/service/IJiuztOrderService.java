package com.zeroy.huamei.hospital.jiuzt.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.jiuzt.order.entity.JiuztOrder;

import java.util.List;

/**
 * @author lty
 */
public interface IJiuztOrderService extends IService<JiuztOrder> {
    JiuztOrder getByJiuztPrescription(Long jiuztPrescriptionId);

    JiuztOrder getByOrderNo(String orderNo);

    void syncOrderStatus(List<Long> prescriptionIds);
}
