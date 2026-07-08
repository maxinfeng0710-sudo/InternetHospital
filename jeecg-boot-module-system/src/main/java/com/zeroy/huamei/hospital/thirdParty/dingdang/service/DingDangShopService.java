package com.zeroy.huamei.hospital.thirdParty.dingdang.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.thirdParty.dingdang.entity.DingDangShop;

import java.util.List;

/**
 * @author qyw
 */
public interface DingDangShopService extends IService<DingDangShop> {
    DingDangShop getByShopId(Long shopId);

    void saveShop(List<DingDangShop> shops);
}
