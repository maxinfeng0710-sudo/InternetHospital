package com.zeroy.huamei.hospital.yanXiaoYiSession.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zeroy.huamei.hospital.yanXiaoYiSession.entity.YanXiaoYiSession;
import org.jeecg.common.api.vo.Result;

import java.io.IOException;

/**
 * @author MXF
 * @date 2024/7/30
 */
public interface YanXiaoYiSessionService extends IService<YanXiaoYiSession> {
    /**
     * 根据sessionId获取信息
     * @param sessionId
     * @param phone
     * @return
     */
    Result<?> findById(String sessionId, String phone);


    /**
     * 调用眼小医接口获取报告url
     * @param sessionId
     * @return
     */
    Result<?> getReportUrl(String sessionId) throws IOException;
}
