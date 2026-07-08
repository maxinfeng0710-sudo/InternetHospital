package com.zeroy.huamei.hospital.jiuzt.express.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.jiuzt.express.entity.JiuztExpressStatus;
import com.zeroy.huamei.hospital.jiuzt.express.mapper.JiuztExpressStatusMapper;
import com.zeroy.huamei.hospital.jiuzt.express.service.IJiuztExpressStatusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author lty
 */
@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class JiuztExpressStatusServiceImpl extends ServiceImpl<JiuztExpressStatusMapper, JiuztExpressStatus> implements IJiuztExpressStatusService {


    @Override
    public JiuztExpressStatus getByExpressId(Long expressId) {
        return this.getOne(
                new LambdaQueryWrapper<JiuztExpressStatus>()
                        .eq(JiuztExpressStatus::getExpressId,expressId)
        );
    }
}
