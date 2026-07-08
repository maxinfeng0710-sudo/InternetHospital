package com.zeroy.huamei.hospital.express.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.express.entity.ExpressConfig;
import com.zeroy.huamei.hospital.express.mapper.ExpressConfigMapper;
import org.springframework.stereotype.Service;

@Service
@DS("hmService")
public class ExpressConfigServiceImpl extends ServiceImpl<ExpressConfigMapper, ExpressConfig> {

    public ExpressConfig getJDConfig() {
        return this.getOne(
                new LambdaQueryWrapper<ExpressConfig>()
                        .eq(ExpressConfig::getType, ExpressConfig.TYPE_JD),
                false
        );
    }
}
