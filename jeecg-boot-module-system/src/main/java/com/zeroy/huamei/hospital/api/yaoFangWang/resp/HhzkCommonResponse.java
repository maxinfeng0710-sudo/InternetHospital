package com.zeroy.huamei.hospital.api.yaoFangWang.resp;

import lombok.Data;

/**
 * 公共响应实体
 * 所有接口统一返回格式
 */
@Data
public class HhzkCommonResponse<T> {
    /**
     * 响应状态码 1=正常 -1=业务异常 等
     */
    private Integer code;
    /**
     * 响应结果体
     */
    private T result;
    /**
     * 响应描述
     */
    private String msg;
}
