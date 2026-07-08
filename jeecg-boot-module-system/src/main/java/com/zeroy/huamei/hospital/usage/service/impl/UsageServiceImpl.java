package com.zeroy.huamei.hospital.usage.service.impl;

import com.zeroy.huamei.hospital.usage.entity.Usage;
import com.zeroy.huamei.hospital.usage.mapper.UsageMapper;
import com.zeroy.huamei.hospital.usage.service.IUsageService;
import org.springframework.stereotype.Service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 用法定义
 * @Author: zeroy-cloud
 * @Date:   2021-07-04
 * @Version: V1.0
 */
@Service
@DS("hmService")
public class UsageServiceImpl extends ServiceImpl<UsageMapper, Usage> implements IUsageService {

}
