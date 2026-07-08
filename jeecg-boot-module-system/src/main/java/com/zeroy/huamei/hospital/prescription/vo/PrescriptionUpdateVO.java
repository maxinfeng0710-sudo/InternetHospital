package com.zeroy.huamei.hospital.prescription.vo;

import lombok.Data;

/**
 * @author lty
 */
@Data
public class PrescriptionUpdateVO {
    // 1-待支付；2-配货中；3-配送中；8-已完成；
    private Integer status;

    // 物流号
    private String deliveryWaybillCode;

    // 快递公司
    private String delivery;
}
