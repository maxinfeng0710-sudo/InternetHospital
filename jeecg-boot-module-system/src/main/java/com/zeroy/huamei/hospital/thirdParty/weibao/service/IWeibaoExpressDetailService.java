package com.zeroy.huamei.hospital.thirdParty.weibao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoExpressDetail;

import java.util.List;

/**
 * @author lty
 */
public interface IWeibaoExpressDetailService extends IService<WeibaoExpressDetail> {
    WeibaoExpressDetail getNewestByOrderNo(String orderNo);

    List<WeibaoExpressDetail> getByWaybillAndOrderNo(String waybillCode, String orderNo);
}
