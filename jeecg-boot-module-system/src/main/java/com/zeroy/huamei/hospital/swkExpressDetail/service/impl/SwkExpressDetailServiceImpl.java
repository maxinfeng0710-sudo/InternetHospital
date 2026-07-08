package com.zeroy.huamei.hospital.swkExpressDetail.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.swkExpressDetail.dto.ShopDTO;
import com.zeroy.huamei.hospital.swkExpressDetail.entity.SwkExpressDetail;
import com.zeroy.huamei.hospital.swkExpressDetail.mapper.SwkExpressDetailMapper;
import com.zeroy.huamei.hospital.swkExpressDetail.service.SwkExpressDetailService;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.service.IShopOrderService;
import com.zeroy.huamei.shop.service.impl.ShopServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @Description: 数维康物流信息
 * @Author: mxf
 * @Date:   2025年11月26日
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class SwkExpressDetailServiceImpl extends ServiceImpl<SwkExpressDetailMapper, SwkExpressDetail> implements SwkExpressDetailService {
    private final IShopOrderService shopService;


    @Override
    public Result<?> swkLogisticsUpdate(ShopDTO dto) {
        ShopOrder shopOrder = shopService.getById(dto.getId());
        if (dto.getDeliveryStatus().equals(0)) {
            shopOrder.setDeliveryStatus(0);
        }
        if (dto.getDeliveryStatus().equals(1)) {
            shopOrder.setDeliveryStatus(1);
        }
        if (dto.getDeliveryStatus().equals(3)) {
            shopOrder.setDeliveryStatus(3);
        }
        shopService.updateById(shopOrder);

        Long shopOrderId = dto.getId();
        String courierCompany = dto.getCourierCompany();
        String trackingNumber = dto.getTrackingNumber();

        SwkExpressDetail expressDetail = baseMapper.selectOne(
                new LambdaQueryWrapper<SwkExpressDetail>()
                        .eq(SwkExpressDetail::getShopOrderId, shopOrderId)
        );

        if (expressDetail == null) {
            expressDetail = new SwkExpressDetail();
            expressDetail.setCreateTime(new Date());
        }
        expressDetail.setShopOrderId(shopOrderId);
        expressDetail.setCourierCompany(courierCompany);
        expressDetail.setTrackingNumber(trackingNumber);

        this.saveOrUpdate(expressDetail);
        return Result.OK();
    }

    @Override
    public SwkExpressDetail getByShopId(String shopId) {
        return this.getOne(
                new LambdaQueryWrapper<SwkExpressDetail>()
                        .eq(SwkExpressDetail::getShopOrderId, shopId));
    }
}
