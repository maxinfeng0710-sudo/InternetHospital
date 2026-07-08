package com.zeroy.huamei.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.shop.entity.OrderGoods;

import java.util.List;

public interface IOrderGoodsService extends IService<OrderGoods> {
    Integer countGoods(Integer orderId);

    List<OrderGoods> listByOrderId(Integer orderId);
}
