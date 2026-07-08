package com.zeroy.huamei.hospital.prescription.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class WesternPrescriptionItemForPatientVO implements Serializable {
    private static final long serialVersionUID = 1L;

    // 药品名
    private String generalName;
    // 规格
    private String spec;
    // 药物使用总剂量  3（盒）
    private BigDecimal totalDose;
    // 单位  盒
    private String unit;
    // 用药方式  口服
    private String wayTo;
    // 药物使用次剂量  1（袋)
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal secondaryDose;
    // 药物使用剂量单位  袋
    private String doseUnit;
    // 药物使用频次  3次/天
    private String useFrequency;
    // 天数  10（天）
    private Integer days;
    // 价格
    private BigDecimal amount;

    private BigDecimal originalAmount;

    public String getAmount(){
        if (this.amount == null) {
            return "";
        }
        return this.amount.stripTrailingZeros().toPlainString();
    }

    public String getOriginalAmount(){
        if (this.originalAmount == null) {
            return "";
        }
        return this.originalAmount.stripTrailingZeros().toPlainString();
    }
}
