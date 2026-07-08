package com.zeroy.huamei.hospital.rpc.jingDong.dto;

import com.alibaba.fastjson.JSONArray;
import com.zeroy.huamei.hospital.rpc.jingDong.util.JDConstant;
import lombok.Data;

@Data
public class SubscribeTraceDTO {

    // 京东物流运单号，长度1-50，运单号在下单接口中已返回，与物流订单号必填其一
    private String waybillCode;
    // 京东物流订单号，长度1-50，订单号在下单接口中已返回，与物流运单号必填其一
    private String orderCode;
    // 收件人或寄件人手机号后四位，长度1-10
    private String mobile;
    // 下单来源；枚举值：0-c2c；1-b2c；2-c2b；与下单时的入参保持一致；详细说明查看
    private Integer orderOrigin;
    // 客户编码，长度1-32；orderOrigin为 1 或者2时必填；与下单时使用的客户编码保持一致
    private String customerCode;

    public SubscribeTraceDTO() {
        this.orderOrigin = JDConstant.ORDER_ORIGIN;
        this.customerCode = JDConstant.CUSTOMER_CODE;
    }

    public String bodyString() {
        JSONArray bodyArray = new JSONArray();
        bodyArray.add(this);
        return bodyArray.toJSONString();
    }
}
