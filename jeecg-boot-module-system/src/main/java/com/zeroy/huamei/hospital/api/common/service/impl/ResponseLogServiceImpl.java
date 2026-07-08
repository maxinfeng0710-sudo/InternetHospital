package com.zeroy.huamei.hospital.api.common.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.api.common.entity.ResponseLog;
import com.zeroy.huamei.hospital.api.common.mapper.ResponseLogMapper;
import com.zeroy.huamei.hospital.api.common.service.IResponseLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author lty
 */
@Slf4j
@Service
@DS("hmService")
public class ResponseLogServiceImpl extends ServiceImpl<ResponseLogMapper, ResponseLog> implements IResponseLogService {

    /**
     * 保存日志
     *
     * @param method   方法名
     * @param request  请求参数
     * @param response 返回值
     * @param desc     描述
     */
    @Override
    public void saveLog(String method, String request, String response, String desc) {
        ResponseLog requestLog = ResponseLog.responseLog(method, request, response, desc);
        this.getBaseMapper().insert(requestLog);
    }
}
