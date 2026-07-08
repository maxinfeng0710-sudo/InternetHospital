package com.zeroy.huamei.hospital.rpc.business.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.rpc.business.entity.BusinessSystemRpcLog;
import com.zeroy.huamei.hospital.rpc.business.mapper.BusinessSystemRpcLogMapper;
import com.zeroy.huamei.hospital.rpc.business.service.IBusinessSystemRpcLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author lty
 */
@Slf4j
@Service
@DS("hmService")
public class BusinessSystemRpcLogServiceImpl extends ServiceImpl<BusinessSystemRpcLogMapper, BusinessSystemRpcLog> implements IBusinessSystemRpcLogService {

}
