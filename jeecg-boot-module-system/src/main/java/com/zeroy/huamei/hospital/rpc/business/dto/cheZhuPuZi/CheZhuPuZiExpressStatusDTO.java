package com.zeroy.huamei.hospital.rpc.business.dto.cheZhuPuZi;

import com.alibaba.fastjson.JSON;
import com.zeroy.huamei.hospital.rpc.business.dto.BaseDTO;
import lombok.Data;

@Data
public class CheZhuPuZiExpressStatusDTO extends BaseDTO {
    private String thirdPartyId;
    // 订单ID
    private Long orderId;
    // 物流状态
    // 0-配货中；1-已发出；3-已送达
    private Integer status;

    public CheZhuPuZiExpressStatusDTO(){super();}

    public CheZhuPuZiExpressStatusDTO(String thirdPartyId,
                                      Long orderId,
                                      Integer status){
        super();
        this.thirdPartyId = thirdPartyId;
        this.orderId = orderId;
        this.status = status;
    }

    public String toJSONString() {
        return JSON.toJSONString(this);
    }
}
