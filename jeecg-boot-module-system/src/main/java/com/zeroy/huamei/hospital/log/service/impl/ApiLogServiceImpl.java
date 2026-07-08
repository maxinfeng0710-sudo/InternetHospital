package com.zeroy.huamei.hospital.log.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.log.entity.ApiLog;
import com.zeroy.huamei.hospital.log.mapper.ApiLogMapper;
import com.zeroy.huamei.hospital.log.service.IApiLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@DS("hmService")
@RequiredArgsConstructor
public class ApiLogServiceImpl extends ServiceImpl<ApiLogMapper, ApiLog> implements IApiLogService {
}
