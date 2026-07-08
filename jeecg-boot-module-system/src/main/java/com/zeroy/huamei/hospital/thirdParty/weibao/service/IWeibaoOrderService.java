package com.zeroy.huamei.hospital.thirdParty.weibao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoOrder;

/**
 * @author lty
 */
public interface IWeibaoOrderService extends IService<WeibaoOrder> {
    WeibaoOrder getByOrderNo(String orderNo);

    WeibaoOrder getEnabledByHuameiOrderId(Number id);
}
