package com.zeroy.huamei.hospital.patient.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author MXF
 * @date 2026/2/28
 */
@Data
public class TaiKangRefundDTO {
//    订单号
    private String taiKangOrder;
//    价格
    private BigDecimal price;
}
