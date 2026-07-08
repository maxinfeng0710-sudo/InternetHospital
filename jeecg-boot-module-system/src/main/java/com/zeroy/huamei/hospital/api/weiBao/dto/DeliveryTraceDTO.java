package com.zeroy.huamei.hospital.api.weiBao.dto;

import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import lombok.Data;

import java.util.Date;

@Data
public class DeliveryTraceDTO extends BaseDTO {

    // 下单接口返回的订单号
    private String orderNo;

    // 物流单号（O2O不需要传递）
    private String deliveryExpressNbr;

    // 操作时间
    private Date operationTime;

    // 节点描述
    private String operationRemark;

    // 状态枚举  10-已发货；20-已完成
    private Integer state;
}
