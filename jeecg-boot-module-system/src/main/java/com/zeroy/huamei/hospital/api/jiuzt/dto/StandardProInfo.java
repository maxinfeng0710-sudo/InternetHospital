package com.zeroy.huamei.hospital.api.jiuzt.dto;

import lombok.Data;

/**
 * 标品信息
 */
@Data
public class StandardProInfo {
    /**
     * 渠道服务编码
     */
    private String channelCode;
    /**
     * 标品code
     */
    private String code;
    /**
     * 更新类型
     */
    private Integer type;
    /**
     * 更新时间
     */
    private Long updateTime;
}
