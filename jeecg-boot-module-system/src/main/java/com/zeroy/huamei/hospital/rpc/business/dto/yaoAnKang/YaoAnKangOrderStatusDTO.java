package com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.hospital.quoteinterrogation.entity.QuoteInterrogation;
import com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.common.BaseDTO;
import com.zeroy.huamei.shop.entity.ShopOrder;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
public class YaoAnKangOrderStatusDTO extends BaseDTO {
    // yao_an_kang_order_id
    private String thirdPartyId;
    // huamei_order或者shop_order ID
    private String orderId;
    // 状态枚举项：10-提交、11-进行中、20-完成、30取消（也可代表退款）
    private Integer status;
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;


    public YaoAnKangOrderStatusDTO(){
        super();
    }

    public YaoAnKangOrderStatusDTO(ShopOrder order, Integer status){
        super();
        this.thirdPartyId = order.getThirdPartyId();
        this.orderId = order.getId().toString();
        this.status = status;
        this.payTime = order.getPayTime();
        this.updateTime = new Date();
    }

    public YaoAnKangOrderStatusDTO(QuoteInterrogation interrogation, HuameiOrder order, Long id, Integer status){
        super();
        this.thirdPartyId = interrogation.getThirdPartyId();
        this.orderId = id.toString();
        this.status = status;
        this.payTime = order.getPayTime();
        this.updateTime = new Date();
    }

    public JSONObject toJSON() {
        return JSONObject.parseObject(JSON.toJSONString(this));
    }

}
