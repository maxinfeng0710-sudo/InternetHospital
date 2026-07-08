package com.zeroy.huamei.hospital.rpc.webao.dto.req;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

@Data
public abstract class BaseSign implements Serializable {

    /**
     * 签名
     */
    private String sign;

    /**
     * 时间戳
     */
    private Long timestamp;

    /**
     * 扩展数据
     */
    private Map<String, Object> extParam;

}
