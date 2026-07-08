package com.zeroy.huamei.hospital.api.jiuzt.dto;

import lombok.Data;

@Data
public abstract class BaseParam {
    /**
     * 开放商城分配的appkey
     */
    private String appkey;
    /**
     * 调用开放商城生成的签名
     */
    private String sign;
    /**
     * 请求时间戳(当前毫秒数)
     */
    private Long time;
}
