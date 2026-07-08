package com.zeroy.huamei.hospital.thirdParty.weibao.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoExpress;
import com.zeroy.huamei.hospital.thirdParty.weibao.mapper.WeibaoExpressMapper;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoExpressService;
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
public class WeibaoExpressServiceImpl extends ServiceImpl<WeibaoExpressMapper, WeibaoExpress> implements IWeibaoExpressService {

    @Override
    public WeibaoExpress getByOrderNoAndExpressNo(String orderNo, String deliveryExpressNbr) {
        return this.getOne(
                new LambdaQueryWrapper<WeibaoExpress>()
                        .eq(WeibaoExpress::getOrderNo, orderNo)
                        .eq(WeibaoExpress::getDeliveryExpressNbr, deliveryExpressNbr)
        );
    }

    @Override
    public List<WeibaoExpress> listByHuameiOrderId(Long id) {
        return this.list(
                new LambdaQueryWrapper<WeibaoExpress>()
                        .eq(WeibaoExpress::getHuameiOrderId, id)
        );
    }
}
