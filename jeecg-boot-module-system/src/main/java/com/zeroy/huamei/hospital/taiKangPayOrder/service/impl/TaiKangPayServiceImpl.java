package com.zeroy.huamei.hospital.taiKangPayOrder.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.taiKangPayOrder.entity.TaiKangPayOrder;
import com.zeroy.huamei.hospital.taiKangPayOrder.mapper.TaiKangPayMapper;
import com.zeroy.huamei.hospital.taiKangPayOrder.service.TaiKangPayService;
import org.springframework.stereotype.Service;

/**
 * @author MXF
 * @date 2024/12/23
 */
@Service
@DS("hmService")
public class TaiKangPayServiceImpl extends ServiceImpl<TaiKangPayMapper, TaiKangPayOrder> implements TaiKangPayService {
}
