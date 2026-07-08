package com.zeroy.huamei.hospital.doctor.vo;

import lombok.Data;

/**
 * @author lty
 */
@Data
public class InquiryInfoVO {

    /**
     * 接诊状态
     * 0-未接诊；1-已完成；2-不接诊；3-接诊中
     */
    private Integer interrogationState;
    /**
     * 支付状态
     * 1-已支付；0-未支付
     */
    private Boolean isPaid;
}
