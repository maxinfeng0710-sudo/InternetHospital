package com.zeroy.huamei.hospital.thirdParty.weibao.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoOrder;
import com.zeroy.huamei.hospital.thirdParty.weibao.mapper.WeibaoOrderMapper;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author lty
 */
@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class WeibaoOrderServiceImpl extends ServiceImpl<WeibaoOrderMapper, WeibaoOrder> implements IWeibaoOrderService {

    @Override
    public WeibaoOrder getByOrderNo(String orderNo) {
        return this.getOne(
            new LambdaQueryWrapper<WeibaoOrder>()
                    .eq(WeibaoOrder::getOrderNo, orderNo)
        );
    }

    @Override
    public WeibaoOrder getEnabledByHuameiOrderId(Number id) {
        return this.getOne(
                new LambdaQueryWrapper<WeibaoOrder>()
                        .eq(WeibaoOrder::getHuameiOrderId, id)
                        .eq(WeibaoOrder::getIsEnabled, true)
        );
    }
}
