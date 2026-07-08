package com.zeroy.huamei.hospital.express.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.express.entity.HuameiExpress;
import com.zeroy.huamei.hospital.express.mapper.HuameiExpressMapper;
import org.springframework.stereotype.Service;

@Service
@DS("hmService")
public class HuameiExpressServiceImpl extends ServiceImpl<HuameiExpressMapper, HuameiExpress> {

    public HuameiExpress getByWaybillCode(String waybillCode) {
        return this.getOne(new LambdaQueryWrapper<HuameiExpress>().eq(HuameiExpress::getDeliveryWaybillCode, waybillCode), false);
    }

    public HuameiExpress getByOrderId(Number id, int source) {
        return this.getOne(
                new LambdaQueryWrapper<HuameiExpress>()
                        .eq(HuameiExpress::getOrderId, id)
                        .eq(HuameiExpress::getSource, source),
                false
        );
    }
}
