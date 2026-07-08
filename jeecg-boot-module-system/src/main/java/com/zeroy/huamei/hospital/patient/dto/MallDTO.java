package com.zeroy.huamei.hospital.patient.dto;

import lombok.Data;

/**
 * @author MXF
 * @date 2025/10/21
 */
@Data
public class MallDTO {
//    唯一id
    private String orderId;
//    金额
    private String payAmount;
//    回传地址
    private String callbackUrl;
//    商品名
    private String productDescription;
}
