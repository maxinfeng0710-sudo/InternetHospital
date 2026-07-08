package com.zeroy.huamei.hospital.rpc.business.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 业务系统请求日志
 *
 * @author lty
 */
@Data
@TableName("business_system_rpc_log")
public class BusinessSystemRpcLog {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 1-发起问诊；2-医生接诊；3-问诊小结
     */
    private int apiType;
    /**
     * 请求URL
     */
    private String url;
    /**
     * 请求参数
     */
    private String requestParam;
    /**
     * 返回参数
     */
    private String response;
    /**
     * 是否成功
     */
    private boolean isSuccess;
    /**
     * 是否重试
     */
    private boolean isRetry;
    /**
     * 问诊ID
     */
    private Long interrogationId;

    private static final int API_TYPE_SAVE_PATIENT = 1;
    private static final int API_TYPE_ADD_VIDEO_RECORD = 2;
    private static final int API_TYPE_DOCTOR_ACCEPT = 3;
    private static final int API_TYPE_SAVE_SUMMARY = 4;
    private static final int API_TYPE_ZHONG_YOU = 5;
    private static final int API_TYPE_OUTPATIENT_INSURANCE = 6;
    private static final int API_TYPE_MINGYA_QUOTE_INTERROGATION = 7;
    private static final int API_TYPE_MINGYA_MEDICATION_REMINDER = 8;
    private static final int API_TYPE_MINGYA_SHOP_ORDER = 9;
    private static final int API_TYPE_GONG_YIN_AN_SHENG = 10;
    private static final int API_TYPE_YAO_AN_KANG = 11;
    private static final int API_TYPE_CHE_ZHU_PU_ZI = 12;
    private static final String SUCCESS_CODE = "code";

    public static BusinessSystemRpcLog buildOutpatientInsuranceLog(String url, String request, JSONObject response) {
        BusinessSystemRpcLog log = new BusinessSystemRpcLog();
        log.setCreateTime(new Date());
        log.setApiType(API_TYPE_OUTPATIENT_INSURANCE);
        log.setUrl(url);
        log.setRequestParam(request);
        log.setResponse(response == null ? null : response.toJSONString());
        // 这个接口返回的是密文，不做解密，直接入库
        log.setSuccess(true);
        log.setRetry(false);
        return log;
    }

    public static BusinessSystemRpcLog buildZhongYou(String url, String request, JSONObject response) {
        BusinessSystemRpcLog log = new BusinessSystemRpcLog();
        log.setCreateTime(new Date());
        log.setApiType(API_TYPE_ZHONG_YOU);
        log.setUrl(url);
        log.setRequestParam(request);
        log.setResponse(response == null? null : response.toJSONString());
        // 这个接口返回的是密文，不做解密，直接入库
        log.setSuccess(true);
        log.setRetry(false);
        return log;
    }

    public static BusinessSystemRpcLog buildAddPatientLog(String url, String request, JSONObject response) {
        BusinessSystemRpcLog log = new BusinessSystemRpcLog();
        log.setCreateTime(new Date());
        log.setApiType(API_TYPE_SAVE_PATIENT);
        log.setUrl(url);
        log.setRequestParam(request);
        log.setResponse(response.toJSONString());
        log.setSuccess(response.getIntValue(SUCCESS_CODE) == 2000);
        log.setRetry(false);
        return log;
    }

    public static BusinessSystemRpcLog buildVideoRecordLog(String url, JSONObject request, JSONObject response, Long interrogationId) {
        BusinessSystemRpcLog log = new BusinessSystemRpcLog();
        log.setCreateTime(new Date());
        log.setApiType(API_TYPE_ADD_VIDEO_RECORD);
        log.setUrl(url);
        log.setRequestParam(request.toJSONString());
        log.setResponse(response.toJSONString());
        log.setSuccess(response.getIntValue(SUCCESS_CODE) == 2000);
        log.setRetry(false);
        log.setInterrogationId(interrogationId);
        return log;
    }

    public static BusinessSystemRpcLog buildDoctorAcceptLog(String url, JSONObject request, JSONObject response, Long interrogationId) {
        BusinessSystemRpcLog log = new BusinessSystemRpcLog();
        log.setCreateTime(new Date());
        log.setApiType(API_TYPE_DOCTOR_ACCEPT);
        log.setUrl(url);
        log.setRequestParam(request.toJSONString());
        log.setResponse(response.toJSONString());
        log.setSuccess(response.getIntValue(SUCCESS_CODE) == 2000);
        log.setRetry(false);
        log.setInterrogationId(interrogationId);
        return log;
    }

    public static BusinessSystemRpcLog buildSummaryLog(String url, String request, JSONObject response, Long interrogationId) {
        BusinessSystemRpcLog log = new BusinessSystemRpcLog();
        log.setCreateTime(new Date());
        log.setApiType(API_TYPE_SAVE_SUMMARY);
        log.setUrl(url);
        log.setRequestParam(request);
        log.setResponse(response.toJSONString());
        log.setSuccess(response.getIntValue(SUCCESS_CODE) == 2000);
        log.setRetry(false);
        log.setInterrogationId(interrogationId);
        return log;
    }

    public static BusinessSystemRpcLog buildMingyaShopOrderLog(String url, JSONObject request, JSONObject response) {
        BusinessSystemRpcLog log = new BusinessSystemRpcLog();
        log.setCreateTime(new Date());
        log.setApiType(API_TYPE_MINGYA_SHOP_ORDER);
        log.setUrl(url);
        log.setRequestParam(request.toJSONString());
        log.setResponse(response.toJSONString());
        log.setSuccess(response.getIntValue(SUCCESS_CODE) == 2000);
        log.setRetry(false);
        return log;
    }

    public static BusinessSystemRpcLog buildMingyaMedicationReminderLog(String url, JSONObject request, JSONObject response) {
        BusinessSystemRpcLog log = new BusinessSystemRpcLog();
        log.setCreateTime(new Date());
        log.setApiType(API_TYPE_MINGYA_MEDICATION_REMINDER);
        log.setUrl(url);
        log.setRequestParam(request.toJSONString());
        log.setResponse(response.toJSONString());
        log.setSuccess(response.getIntValue(SUCCESS_CODE) == 2000);
        log.setRetry(false);
        return log;
    }

    public static BusinessSystemRpcLog buildMingyaQuoteInterrogationLog(String url, JSONObject request, JSONObject response) {
        BusinessSystemRpcLog log = new BusinessSystemRpcLog();
        log.setCreateTime(new Date());
        log.setApiType(API_TYPE_MINGYA_QUOTE_INTERROGATION);
        log.setUrl(url);
        log.setRequestParam(request.toJSONString());
        log.setResponse(response.toJSONString());
        log.setSuccess(response.getIntValue(SUCCESS_CODE) == 2000);
        log.setRetry(false);
        return log;
    }

    public static BusinessSystemRpcLog buildGongYinAnShengLog(String url, JSONObject request, JSONObject response) {
        BusinessSystemRpcLog log = new BusinessSystemRpcLog();
        log.setCreateTime(new Date());
        log.setApiType(API_TYPE_GONG_YIN_AN_SHENG);
        log.setUrl(url);
        log.setRequestParam(request.toJSONString());
        log.setResponse(response.toJSONString());
        log.setSuccess(response.getIntValue(SUCCESS_CODE) == 200);
        log.setRetry(false);
        return log;
    }

    public static BusinessSystemRpcLog buildYaoAnKangLog(String url, JSONObject request, JSONObject response) {
        BusinessSystemRpcLog log = new BusinessSystemRpcLog();
        log.setCreateTime(new Date());
        log.setApiType(API_TYPE_YAO_AN_KANG);
        log.setUrl(url);
        log.setRequestParam(request.toJSONString());
        log.setResponse(response.toJSONString());
        log.setSuccess(response.getIntValue(SUCCESS_CODE) == 2000);
        log.setRetry(false);
        return log;
    }

    public static BusinessSystemRpcLog buildCheZhuPuZiLog(String url, String request, JSONObject response) {
        BusinessSystemRpcLog log = new BusinessSystemRpcLog();
        log.setCreateTime(new Date());
        log.setApiType(API_TYPE_CHE_ZHU_PU_ZI);
        log.setUrl(url);
        log.setRequestParam(request);
        log.setResponse(response.toJSONString());
        log.setSuccess(response.getIntValue(SUCCESS_CODE) == 2000);
        log.setRetry(false);
        return log;
    }
}
