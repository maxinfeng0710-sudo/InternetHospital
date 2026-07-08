package com.zeroy.huamei.hospital.familyfiles.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class InsuranceCalcResponseDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;

    // 处方总价
    private BigDecimal medicalTotalAmount;
    // 物流总价
    private BigDecimal expressTotalAmount;
    // 原总价
    private BigDecimal originalAmount;
    // 保险赔付金额
    private BigDecimal insuranceClaim;
    // 商品优惠金额
    private BigDecimal medicalDiscount;
    // 物流优惠金额
    private BigDecimal expressDiscount;
    // 总优惠金额
    private BigDecimal totalDiscount;
    // 实付金额
    private BigDecimal actualAmount;

    public InsuranceCalcResponseDTO(){}

    public InsuranceCalcResponseDTO(InsuranceCalcRequestDTO request){
        this.medicalTotalAmount = request.getMedicalTotalAmount();
        this.expressTotalAmount = request.getExpressTotalAmount();
        this.originalAmount = this.medicalTotalAmount.add(this.expressTotalAmount);
        this.insuranceClaim = BigDecimal.ZERO;
        this.medicalDiscount = BigDecimal.ZERO;
        this.expressDiscount = BigDecimal.ZERO;
        this.totalDiscount = BigDecimal.ZERO;
        this.actualAmount = this.originalAmount;
    }

}
