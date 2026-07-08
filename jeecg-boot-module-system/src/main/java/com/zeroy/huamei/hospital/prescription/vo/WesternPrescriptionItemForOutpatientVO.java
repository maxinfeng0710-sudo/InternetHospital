package com.zeroy.huamei.hospital.prescription.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class WesternPrescriptionItemForOutpatientVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long shopId;

    private Long merchantId;

    private BigDecimal totalDose;

    private String wayTo;

    private String doseUnit;

    private Integer days;

    private String useFrequency;

    private BigDecimal secondaryDose;

    private Integer count;

    private BigDecimal price;

}
