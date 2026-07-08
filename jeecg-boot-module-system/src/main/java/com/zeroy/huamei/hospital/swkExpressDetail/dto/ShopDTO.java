package com.zeroy.huamei.hospital.swkExpressDetail.dto;

import lombok.Data;

/**
 * @author MXF
 * @date 2025/11/27
 */
@Data
public class ShopDTO {
    private Long id;
    // 物流状态：0-未发货；1-已发货；2-已退回；3-已送达  字典,名称 swk_logistics_status
    private Integer deliveryStatus;
//    快递公司
    private String courierCompany;
//    物流单号
    private String trackingNumber;

}
