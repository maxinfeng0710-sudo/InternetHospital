package com.zeroy.huamei.hospital.api.common.entity;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.api.common.dto.ApiResult;
import lombok.Data;

import java.util.Date;

/**
 * 请求日志
 *
 * @author lty
 */
@Data
@TableName("rpc_log")
public class ResponseLog {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 1.请求九州通；2.收到九州通请求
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
    /**
     * 方法名
     */
    private String method;
    /**
     * 方法描述
     */
    private String methodDesc;

    private ResponseLog() {
    }

    private static final String CODE_KEY = "code";

    public static ResponseLog responseLog(String method, String request, String response, String desc) {
        ResponseLog log = new ResponseLog();
        log.setApiType(2);
        log.setMethod(method);
        log.setMethodDesc(desc);
        log.setRequestParam(request);
        log.setResponse(response);
        log.setCreateTime(new Date());
        log.setSuccess(JSON.parseObject(response).getIntValue(CODE_KEY) == ApiResult.CodeEnum.SUCCESS.getCode());
        return log;
    }
}
