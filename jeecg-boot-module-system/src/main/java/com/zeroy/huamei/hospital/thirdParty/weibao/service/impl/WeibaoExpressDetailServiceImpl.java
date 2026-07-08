package com.zeroy.huamei.hospital.thirdParty.weibao.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoExpressDetail;
import com.zeroy.huamei.hospital.thirdParty.weibao.mapper.WeibaoExpressDetailMapper;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoExpressDetailService;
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
public class WeibaoExpressDetailServiceImpl extends ServiceImpl<WeibaoExpressDetailMapper, WeibaoExpressDetail> implements IWeibaoExpressDetailService {

    @Override
    public WeibaoExpressDetail getNewestByOrderNo(String orderNo) {
        return this.getOne(
                new LambdaQueryWrapper<WeibaoExpressDetail>()
                        .eq(WeibaoExpressDetail::getOrderNo, orderNo)
                        .orderByDesc(WeibaoExpressDetail::getOperationTime),
                false
        );
    }

    @Override
    public List<WeibaoExpressDetail> getByWaybillAndOrderNo(String waybillCode, String orderNo) {
        return this.list(
                new LambdaQueryWrapper<WeibaoExpressDetail>()
                        .eq(WeibaoExpressDetail::getDeliveryExpressNbr, waybillCode)
                        .eq(WeibaoExpressDetail::getOrderNo, orderNo)
                        .orderByDesc(WeibaoExpressDetail::getOperationTime)
        );
    }
}
