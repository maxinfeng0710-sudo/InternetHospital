package com.zeroy.huamei.shop.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.shop.entity.OrderAddress;
import com.zeroy.huamei.shop.mapper.OrderAddressMapper;
import com.zeroy.huamei.shop.service.IOrderAddressService;
import org.springframework.stereotype.Service;

@Service
@DS("hmService")
public class OrderAddressServiceImpl extends ServiceImpl<OrderAddressMapper, OrderAddress> implements IOrderAddressService {

    @Override
    public OrderAddress getByOrderId(Integer orderId) {
        return this.getOne(
                new LambdaQueryWrapper<OrderAddress>()
                        .eq(OrderAddress::getOrderId, orderId),
                false
        );
    }

    @Override
    public void removeByOrderId(Integer orderId) {
        this.remove(
                new LambdaQueryWrapper<OrderAddress>()
                        .eq(OrderAddress::getOrderId, orderId)
        );
    }
}
