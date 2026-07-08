package com.zeroy.huamei.hospital.api.common.dto.wechatPay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import lombok.Data;

@Data
public class OpenApiPayRequestDTO extends BaseDTO {

    // 微信openid
    private String openId;
    // 金额，单位分
    private String totalFee;
    // 支付订单号
    private String outTradeNo;
    // 支付描述
    private String productTitle;
    // 回调地址
    private String notifyUrl;

    @Override
    public String toString(){
        return JSON.toJSONString(this);
    }

    public JSONObject toJSON(){
        return JSON.parseObject(toString());
    }
}
