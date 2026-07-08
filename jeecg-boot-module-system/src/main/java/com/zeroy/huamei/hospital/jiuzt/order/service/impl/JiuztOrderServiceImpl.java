package com.zeroy.huamei.hospital.jiuzt.order.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.common.ConstantUtil;
import com.zeroy.huamei.hospital.rpc.jiuzt.entity.JiuztPrescription;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IJiuztPrescriptionService;
import com.zeroy.huamei.hospital.jiuzt.order.entity.JiuztOrder;
import com.zeroy.huamei.hospital.jiuzt.order.mapper.JiuztOrderMapper;
import com.zeroy.huamei.hospital.jiuzt.order.service.IJiuztOrderService;
import com.zeroy.huamei.hospital.prescription.entity.Prescription;
import com.zeroy.huamei.hospital.prescription.service.IPrescriptionService;
import com.zeroy.huamei.hospital.rpc.jiuzt.JiuztMallClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author lty
 */
@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class JiuztOrderServiceImpl extends ServiceImpl<JiuztOrderMapper, JiuztOrder> implements IJiuztOrderService {

    private final JiuztMallClient mallClient;
    private final IPrescriptionService westernPrescriptionService;
    private final IJiuztPrescriptionService jiuztPrescriptionService;

    @Override
    public JiuztOrder getByJiuztPrescription(Long jiuztPrescriptionId) {
        QueryWrapper<JiuztOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("jiuzt_prescription_id", jiuztPrescriptionId);
        queryWrapper.eq("enabled", true);
        return this.getOne(queryWrapper);
    }

    @Override
    public JiuztOrder getByOrderNo(String orderNo) {
        QueryWrapper<JiuztOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("order_no", orderNo);
        queryWrapper.eq("enabled", true);
        return this.getOne(queryWrapper);
    }

    @Override
    public void syncOrderStatus(List<Long> prescriptionIds) {
        if (prescriptionIds == null || prescriptionIds.size() == 0) {
            return;
        }
        QueryWrapper<JiuztOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("jiuzt_prescription_id", prescriptionIds);
        queryWrapper.eq("enabled", true);
        queryWrapper.eq("status", JiuztOrder.STATUS_UNPAID);
        List<JiuztOrder> orders = this.list(queryWrapper);
        for (JiuztOrder order : orders) {
            JiuztOrder jiuztOrder = mallClient.queryOrder(order.getOrderNo());
            if (jiuztOrder == null) {
                continue;
            }
            JiuztPrescription jiuztPrescription = jiuztPrescriptionService.getById(order.getJiuztPrescriptionId());
            order.setStatus(jiuztOrder.getStatus());
            order.setAmount(jiuztOrder.getAmount());
            this.updateById(order);
            if (JiuztOrder.STATUS_PAID.equals(jiuztOrder.getStatus())) {
                UpdateWrapper<Prescription> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id", jiuztPrescription.getHmPrescriptionId());
                updateWrapper.set("order_status", ConstantUtil.PRESCRIPTION_ORDER_STATUS_PAID);
                this.westernPrescriptionService.update(updateWrapper);
                this.westernPrescriptionService.dispensingStatus(jiuztPrescription.getHmPrescriptionId(), ConstantUtil.PRESCRIPTION_EXPRESS_STATUS_WAITING);
            } else if (JiuztOrder.STATUS_CLOSED.equals(jiuztOrder.getStatus())) {
                UpdateWrapper<Prescription> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id", jiuztPrescription.getHmPrescriptionId());
                updateWrapper.set("order_status", ConstantUtil.PRESCRIPTION_ORDER_STATUS_EXPIRE);
                this.westernPrescriptionService.update(updateWrapper);
            }
        }

    }
}
