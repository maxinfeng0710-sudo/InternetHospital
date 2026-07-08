package com.zeroy.huamei.shop.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.mapper.OrderGoodsMapper;
import com.zeroy.huamei.shop.service.IOrderGoodsService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@DS("hmService")
public class OrderGoodsServiceImpl extends ServiceImpl<OrderGoodsMapper, OrderGoods> implements IOrderGoodsService {

    @Override
    public Integer countGoods(Integer orderId) {
        return this.getBaseMapper().countGoods(orderId);
    }

    @Override
    public List<OrderGoods> listByOrderId(Integer orderId) {
        return this.list(
                new LambdaQueryWrapper<OrderGoods>()
                        .eq(OrderGoods::getOrderId, orderId)
        );
    }
}
