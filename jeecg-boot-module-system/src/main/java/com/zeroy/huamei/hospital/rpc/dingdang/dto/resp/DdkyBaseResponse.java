package com.zeroy.huamei.hospital.rpc.dingdang.dto.resp;


import lombok.Data;

import java.io.Serializable;

/**
 * 叮当接口通用响应基类
 */
@Data
public class DdkyBaseResponse<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 响应码
     */
    private String code;

    /**
     * 响应信息
     */
    private String msg;


    private String channelType;

    /**
     * 响应数据
     */
    private T data;

    /**
     * 是否成功
     */
    public boolean isSuccess() {
        return "0".equals(code);
    }
}