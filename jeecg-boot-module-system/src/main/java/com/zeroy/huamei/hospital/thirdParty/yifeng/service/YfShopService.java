package com.zeroy.huamei.hospital.thirdParty.yifeng.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfShop;

import java.util.List;

/**
 * @author qyw
 */
public interface YfShopService extends IService<YfShop> {

    List<YfShop> findPointsWithinDistance(String lng, String lat);

}
