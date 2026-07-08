package com.zeroy.huamei.hospital.optometryOrder.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.optometryOrder.entity.OptometryOrder;
import com.zeroy.huamei.hospital.optometryOrder.mapper.OptometryOrderMapper;
import com.zeroy.huamei.hospital.optometryOrder.service.OptometryOrderService;
import org.springframework.stereotype.Service;

/**
 * @author MXF
 * @date 2023/12/26
 */
@DS("hmService")
@Service
public class OptometryOrderServiceImpl extends ServiceImpl<OptometryOrderMapper, OptometryOrder> implements OptometryOrderService {
}
