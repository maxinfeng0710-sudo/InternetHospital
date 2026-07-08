package com.zeroy.huamei.hospital.rpc.jiuzt.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 请求日志
 *
 * @author lty
 */
@TableName("rpc_log")
@Data
public class RequestLog {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 1.请求九州通
     * 2.收到九州通请求
     * 3.CA签章
     * 4.CA加盖章
     * 5.京东
     * 6.暖哇
     * 7.中建
     * 8.处方中心
     * 9.微保
     * 10.益丰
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
     * 返回
     */
    private String response;
    /**
     * 请求是否成功
     */
    private boolean isSuccess;

    private RequestLog() {
    }


    private static final String SUCCESS_KEY = "success";

    /**
     * 构建请求日志
     */
    public static RequestLog requestLog(String url, String requestParam, JSONObject response) {
        RequestLog log = new RequestLog();
        log.url = url;
        log.requestParam = requestParam;
        log.response = response.toJSONString();
        log.createTime = new Date();
        if (response.getBoolean(SUCCESS_KEY)) {
            log.isSuccess = true;
        } else {
            log.isSuccess = false;
        }
        return log;
    }

    public static RequestLog requestCALog(String url, String param, JSONObject response) {
        RequestLog log = new RequestLog();
        log.url = url;
        log.requestParam = param;
        log.response = response.toJSONString();
        log.createTime = new Date();
        if (response.getIntValue("ret_code") == 0) {
            log.isSuccess = true;
        } else {
            log.isSuccess = false;
        }
        return log;
    }

    public static RequestLog requestLog(String url, String body, String result, boolean isSuccess) {
        RequestLog log = new RequestLog();
        log.url = url;
        log.requestParam = body;
        log.response = result;
        log.createTime = new Date();
        log.isSuccess = isSuccess;
        return log;
    }
}
