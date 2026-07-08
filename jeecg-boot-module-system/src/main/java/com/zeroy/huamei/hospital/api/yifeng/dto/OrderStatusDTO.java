package com.zeroy.huamei.hospital.api.yifeng.dto;

import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import lombok.Data;

//订单状态推送
@Data
public class OrderStatusDTO extends BaseDTO {

    //渠道标识
    private String source;

    //益丰 - 三方返回订单编号
    private String thirdPartyId;

    //支付状态：-1 未生效订单；1-未支付；2-已支付；3-已退款；4-已超时取消
    private Integer status;

    private String remark;

}
