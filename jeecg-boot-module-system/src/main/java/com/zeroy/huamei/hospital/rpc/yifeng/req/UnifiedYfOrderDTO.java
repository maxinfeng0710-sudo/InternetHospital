package com.zeroy.huamei.hospital.rpc.yifeng.req;

import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.SerializeWriter;
import com.zeroy.huamei.hospital.rpc.webao.dto.req.BaseSign;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Data
@Accessors(chain = true)
/**
 * 统一下单DTO
 */
public class UnifiedYfOrderDTO extends BaseSign implements Serializable {

    /**
     * 应用代号
     */
    private String appCode;

    /**
     * 支付方式
     */
    private String payCode;

    /**
     * 支付订单号
     */
    private String payOrderNo;

    /**
     * 金额
     */
    private String amount;

    /**
     * 客户端IP
     */
    private String clientIp;

    /**
     * 商品标题
     */
    private String subject;

    /**
     * 商品描述
     */
    private String body;

    /**
     * 回调通知地址（为空则采用MQ进行通知）
     */
    private String notifyUrl;

    /**
     * 回调页面地址
     */
    private String returnUrl;

    /**
     * 渠道用户ID（微信openId）
     */
    private String channelUser;
    /**
     * 付款码
     */
    private String authCode;

    public String toJsonStr(){
        SerializeWriter out = new SerializeWriter();
        String var2;
        try {
            (new JSONSerializer(out)).write(this);
            var2 = out.toString();
        } finally {
            out.close();
        }
        return var2;
    }
}
