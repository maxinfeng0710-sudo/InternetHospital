package com.zeroy.huamei.hospital.log.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.extension.toolkit.SqlHelper;
import com.zeroy.huamei.hospital.log.entity.CallLog;
import com.zeroy.huamei.hospital.log.mapper.CallLogMapper;
import com.zeroy.huamei.hospital.log.service.CallLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Description: 九州通药品信息表
 * @Author: lty
 * @Date: 2022-09-13
 */
@Service
@DS("hmService")
@RequiredArgsConstructor
@Slf4j
public class CallLogServiceImpl extends ServiceImpl<CallLogMapper, CallLog> implements CallLogService {


    @Override
    @DS("hmService")
    public boolean save(CallLog entity) {
        return SqlHelper.retBool(this.getBaseMapper().insert(entity));
    }

}
