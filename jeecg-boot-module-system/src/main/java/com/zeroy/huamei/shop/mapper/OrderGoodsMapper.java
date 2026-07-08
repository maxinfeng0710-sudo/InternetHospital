package com.zeroy.huamei.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroy.huamei.shop.entity.OrderGoods;
import org.apache.ibatis.annotations.Param;

public interface OrderGoodsMapper extends BaseMapper<OrderGoods> {

    Integer countGoods(@Param("orderId") Integer orderId);
}
