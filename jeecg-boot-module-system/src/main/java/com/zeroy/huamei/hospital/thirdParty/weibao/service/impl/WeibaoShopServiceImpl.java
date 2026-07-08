package com.zeroy.huamei.hospital.thirdParty.weibao.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.thirdParty.weibao.entity.WeibaoShop;
import com.zeroy.huamei.hospital.thirdParty.weibao.mapper.WeibaoShopMapper;
import com.zeroy.huamei.hospital.thirdParty.weibao.service.IWeibaoShopService;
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
public class WeibaoShopServiceImpl extends ServiceImpl<WeibaoShopMapper, WeibaoShop> implements IWeibaoShopService {

    @Override
    public WeibaoShop getByShopId(Long merchantId, Long shopId) {
        return this.getOne(
                new LambdaQueryWrapper<WeibaoShop>()
                        .eq(WeibaoShop::getMerchantId, merchantId)
                        .eq(WeibaoShop::getShopId, shopId)
        );
    }

    @Override
    public void saveShop(List<WeibaoShop> shops) {
        for (WeibaoShop shop : shops) {
            WeibaoShop shopOld = this.getOne(
                    new LambdaQueryWrapper<WeibaoShop>()
                            .eq(WeibaoShop::getShopId, shop.getShopId())
                            .eq(WeibaoShop::getMerchantId, shop.getMerchantId())
            );
            if (shopOld == null) {
                this.save(shop);
            } else {
                shopOld.setThirdOpenType(shop.getThirdOpenType());
                shopOld.setMerchantName(shop.getMerchantName());
                this.updateById(shopOld);
            }
        }
    }
}
