package com.zeroy.huamei.hospital.thirdParty.weibao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoExpress;

import java.util.List;

/**
 * @author lty
 */
public interface IWeibaoExpressService extends IService<WeibaoExpress> {
    WeibaoExpress getByOrderNoAndExpressNo(String orderNo, String deliveryExpressNbr);

    List<WeibaoExpress> listByHuameiOrderId(Long id);
}
