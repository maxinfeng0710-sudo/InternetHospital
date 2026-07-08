package com.zeroy.huamei.hospital.rpc.jiuzt.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zeroy.huamei.hospital.rpc.jiuzt.entity.RequestLog;
import com.zeroy.huamei.hospital.rpc.jiuzt.mapper.RequestLogMapper;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IRequestLogService;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.MKeyParamDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.SealSignParamDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author lty
 */
@Slf4j
@Service
@DS("hmService")
public class RequestLogServiceImpl extends ServiceImpl<RequestLogMapper, RequestLog> implements IRequestLogService {
    @Override
    public void saveLog(String url, String param, JSONObject result) {
        RequestLog requestLog = RequestLog.requestLog(url, param, result);
        requestLog.setApiType(1);
        this.getBaseMapper().insert(requestLog);
    }

    @Override
    public void saveCALog(String url, MKeyParamDTO param, JSONObject response) {
        // 不在数据库保存base64的图片和pdf
        if (param != null && param.getSeal() != null) {
            param.getSeal().setPdf(null);
            param.getSeal().setPicture(null);
        }
        if (response != null && response.containsKey("pdf")) {
            response.put("pdf", "");
        }
        RequestLog requestLog = RequestLog.requestCALog(url, JSONObject.toJSONString(param), response);
        requestLog.setApiType(3);
        this.getBaseMapper().insert(requestLog);

    }

    @Override
    public void saveCALog(String url, SealSignParamDTO param, JSONObject response) {
        // 不在数据库保存base64的图片和pdf
        if (param != null && param.getSeal() != null) {
            param.getSeal().setPdf(null);
            //param.getSeal().setPicture(null);
        }
        if (response != null && response.containsKey("pdf")) {
            response.put("pdf", "");
        }
        RequestLog requestLog = RequestLog.requestCALog(url, JSONObject.toJSONString(param), response);
        requestLog.setApiType(4);
        this.getBaseMapper().insert(requestLog);
    }

    @Override
    public void saveJDLog(String url, String body, String result, boolean isSuccess) {
        RequestLog requestLog = RequestLog.requestLog(url, body, result, isSuccess);
        requestLog.setApiType(5);
        this.getBaseMapper().insert(requestLog);
    }

    @Override
    public void saveNuanWaLog(String url, String body, String result, boolean isSuccess) {
        RequestLog requestLog = RequestLog.requestLog(url, body, result, isSuccess);
        requestLog.setApiType(6);
        this.getBaseMapper().insert(requestLog);
    }

    @Override
    public void saveZhongJianLog(String url, String body, String resp, boolean isSuccess) {
        RequestLog requestLog = RequestLog.requestLog(url, body, resp, isSuccess);
        requestLog.setApiType(7);
        this.getBaseMapper().insert(requestLog);
    }

    @Override
    public void savePrescriptionCenterLog(String url, String body, String resp, boolean isSuccess) {
        RequestLog requestLog = RequestLog.requestLog(url, body, resp, isSuccess);
        requestLog.setApiType(8);
        this.getBaseMapper().insert(requestLog);
    }

    @Override
    public void saveWeiBao(String url, String body, String resp, boolean isSuccess) {
        RequestLog requestLog = RequestLog.requestLog(url, body, resp, isSuccess);
        requestLog.setApiType(9);
        this.getBaseMapper().insert(requestLog);
    }

    @Override
    public void saveYf(String url, String body, String resp, boolean isSuccess) {
        RequestLog requestLog = RequestLog.requestLog(url, body, resp, isSuccess);
        requestLog.setApiType(10);
        this.getBaseMapper().insert(requestLog);
    }

    @Override
    public void saveJdWz(String url, String body, String resp, boolean isSuccess) {
        RequestLog requestLog = RequestLog.requestLog(url, body, resp, isSuccess);
        requestLog.setApiType(12);
        this.getBaseMapper().insert(requestLog);
    }

    @Override
    public void saveZyAiWz(String url, String body, String resp, boolean isSuccess) {
        RequestLog requestLog = RequestLog.requestLog(url, body, resp, isSuccess);
        requestLog.setApiType(13);
        this.getBaseMapper().insert(requestLog);
    }

    @Override
    public void saveYanXiaoYi(String url, String body, String resp, boolean isSuccess) {
        RequestLog requestLog = RequestLog.requestLog(url, body, resp, isSuccess);
        requestLog.setApiType(11);
        this.getBaseMapper().insert(requestLog);
    }

    @Override
    public void saveCALog(String url, JSONObject param, JSONObject response) {
        RequestLog requestLog = RequestLog.requestCALog(url, JSONObject.toJSONString(param), response);
        requestLog.setApiType(14);
        this.getBaseMapper().insert(requestLog);
    }

    @Override
    public void saveAiMedicationRecommendations(String url, JSONObject param, JSONObject response) {
        RequestLog requestLog = RequestLog.requestCALog(url, JSONObject.toJSONString(param), response);
        requestLog.setApiType(15);
        this.getBaseMapper().insert(requestLog);
    }

    @Override
    public void saveDingDang(String url, String body, String resp, boolean isSuccess) {
        RequestLog requestLog = RequestLog.requestLog(url, body, resp, isSuccess);
        requestLog.setApiType(17);
        this.getBaseMapper().insert(requestLog);
    }

    @Override
    public void saveYiFeng(String url, String body, String resp, boolean isSuccess) {
        RequestLog requestLog = RequestLog.requestLog(url, body, resp, isSuccess);
        requestLog.setApiType(18);
        this.getBaseMapper().insert(requestLog);
    }
}
