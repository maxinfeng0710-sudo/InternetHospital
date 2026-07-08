package com.zeroy.huamei.hospital.pharmacy.dto;

import com.zeroy.huamei.hospital.pharmacy.entity.PharmacyDecoctingAmount;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 药房代煎费配置
 */
@Data
public class PharmacyDecoctingAmountDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    // 制药方式  1,2,3
    private String[] drugDosage;

    // 每剂费用
    private BigDecimal amount;

    public PharmacyDecoctingAmountDTO(){}

    public PharmacyDecoctingAmountDTO(PharmacyDecoctingAmount pharmacyDecoctingAmount){
        this.drugDosage = pharmacyDecoctingAmount.getDrugDosage().split(",");
        this.amount = pharmacyDecoctingAmount.getAmount();
    }
}
