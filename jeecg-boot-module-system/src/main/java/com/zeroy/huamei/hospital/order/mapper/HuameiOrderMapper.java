package com.zeroy.huamei.hospital.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;

import java.util.List;

public interface HuameiOrderMapper extends BaseMapper<HuameiOrder> {

    List<HuameiOrder> huameiOrders();
}
