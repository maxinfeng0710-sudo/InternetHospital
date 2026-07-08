package com.zeroy.huamei.hospital.thirdParty.yifeng.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.thirdParty.yifeng.mapper.YfShopMapper;
import com.zeroy.huamei.hospital.thirdParty.yifeng.service.YfShopService;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfShop;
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
public class YfShopServiceImpl extends ServiceImpl<YfShopMapper, YfShop> implements YfShopService {

    @Override
    public List<YfShop> findPointsWithinDistance(String lng, String lat) {
        return  this.getBaseMapper().selectfindPointsWithinDistance(lng,lat);
    }
}
