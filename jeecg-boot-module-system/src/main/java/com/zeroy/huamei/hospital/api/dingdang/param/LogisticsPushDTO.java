package com.zeroy.huamei.hospital.api.dingdang.param;

import lombok.Data;
import java.util.List;

@Data
public class LogisticsPushDTO {
    // 三方订单id
    private String orderId;
    // 物流单号
    private String logisticsNo;
    // 物流商名称
    private String deliveryName;
    // 物流明细列表
    private List<DeliveryInfo> deliveryInfos;
}
