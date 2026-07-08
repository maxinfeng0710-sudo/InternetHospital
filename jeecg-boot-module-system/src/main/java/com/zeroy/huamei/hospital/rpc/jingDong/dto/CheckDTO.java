package com.zeroy.huamei.hospital.rpc.jingDong.dto;

import com.alibaba.fastjson.JSONArray;
import lombok.Data;

@Data
public class CheckDTO {
    /**
     * 运单号
     */
    private String waybillCode;

    /**
     * 订单号
     */
    private String orderCode;

    /**
     * 订单来源（1表示某来源，具体含义需根据业务定义）
     */
    private Integer orderOrigin;

    /**
     * 取消类型（1表示某类型，具体含义需根据业务定义）
     */
    private Integer cancelType;

    /**
     * 客户编码
     */
    private String customerCode;

    /**
     * 取消原因
     */
    private String cancelReason;

    /**
     * 取消原因编码
     */
    private String cancelReasonCode;

    public String bodyString(){
        JSONArray bodyArray = new JSONArray();
        bodyArray.add(this);
        return bodyArray.toJSONString();
    }

}
