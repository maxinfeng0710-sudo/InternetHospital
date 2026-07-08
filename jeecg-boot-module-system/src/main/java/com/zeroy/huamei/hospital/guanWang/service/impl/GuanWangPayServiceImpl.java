package com.zeroy.huamei.hospital.guanWang.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.guanWang.entity.GuanWangPayOrder;
import com.zeroy.huamei.hospital.guanWang.mapper.GuanWangPayMapper;
import com.zeroy.huamei.hospital.guanWang.service.GuangWangPayService;
import org.springframework.stereotype.Service;

@Service
@DS("hmService")
public class GuanWangPayServiceImpl extends ServiceImpl<GuanWangPayMapper, GuanWangPayOrder> implements GuangWangPayService {
}
