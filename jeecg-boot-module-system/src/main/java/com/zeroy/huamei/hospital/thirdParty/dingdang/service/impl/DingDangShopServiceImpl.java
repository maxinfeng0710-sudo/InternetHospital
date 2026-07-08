package com.zeroy.huamei.hospital.thirdParty.dingdang.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.thirdParty.dingdang.entity.DingDangShop;
import com.zeroy.huamei.hospital.thirdParty.dingdang.mapper.DingDangShopMapper;
import com.zeroy.huamei.hospital.thirdParty.dingdang.service.DingDangShopService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author qyw
 */
@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class DingDangShopServiceImpl extends ServiceImpl<DingDangShopMapper, DingDangShop> implements DingDangShopService {

    @Override
    public DingDangShop getByShopId(Long shopId) {
        return this.getOne(
                new LambdaQueryWrapper<DingDangShop>()
                        .eq(DingDangShop::getShopId, shopId)
        );
    }

    @Override
    public void saveShop(List<DingDangShop> shops) {
        for (DingDangShop shop : shops) {
            DingDangShop shopOld = this.getOne(
                    new LambdaQueryWrapper<DingDangShop>()
                            .eq(DingDangShop::getShopId, shop.getShopId())

            );
            if (shopOld == null) {
                this.save(shop);
            } else {
                this.updateById(shopOld);
            }
        }
    }
}
