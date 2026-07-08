package com.zeroy.huamei.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.shop.entity.OrderAddress;

public interface IOrderAddressService extends IService<OrderAddress> {
    OrderAddress getByOrderId(Integer orderId);

    void removeByOrderId(Integer orderId);
}
