package com.zeroy.huamei.hospital.api.common.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.api.common.entity.ResponseLog;

/**
 * @author lty
 */
public interface IResponseLogService extends IService<ResponseLog> {
    /**
     * 保存日志
     * @param method 方法名
     * @param request 请求参数
     * @param response 返回值
     * @param desc 描述
     */
    void saveLog(String method,String request,String response,String desc);
}
