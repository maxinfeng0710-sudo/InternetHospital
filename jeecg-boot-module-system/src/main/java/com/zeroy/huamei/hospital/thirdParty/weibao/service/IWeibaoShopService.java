package com.zeroy.huamei.hospital.thirdParty.weibao.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoShop;

import java.util.List;

/**
 * @author lty
 */
public interface IWeibaoShopService extends IService<WeibaoShop> {
    WeibaoShop getByShopId(Long merchantId, Long shopId);

    void saveShop(List<WeibaoShop> shops);
}
