package com.zeroy.huamei.hospital.express.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.express.entity.HuameiExpressDetail;
import com.zeroy.huamei.hospital.express.mapper.HuameiExpressDetailMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@DS("hmService")
public class HuameiExpressDetailServiceImpl extends ServiceImpl<HuameiExpressDetailMapper, HuameiExpressDetail> {

    public HuameiExpressDetail getNewestByWaybill(String deliveryWaybillCode) {
        return this.getOne(
                new LambdaQueryWrapper<HuameiExpressDetail>()
                        .eq(HuameiExpressDetail::getWaybillCode, deliveryWaybillCode)
                        .orderByDesc(HuameiExpressDetail::getOperationTime)
                        .last("LIMIT 1")
        );
    }

    public List<HuameiExpressDetail> getByWaybill(String orderId) {
        return this.list(
                new LambdaQueryWrapper<HuameiExpressDetail>()
                        .eq(HuameiExpressDetail::getOrderId, orderId)
                        .orderByDesc(HuameiExpressDetail::getOperationTime)
        );
    }
}
