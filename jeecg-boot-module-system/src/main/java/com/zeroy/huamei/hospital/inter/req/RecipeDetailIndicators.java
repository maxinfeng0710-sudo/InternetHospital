package com.zeroy.huamei.hospital.inter.req;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class RecipeDetailIndicators implements Serializable {

    private static final long serialVersionUID = -2198296880051047781L;
    private String drcode;
    private String drname;
    private String drmodel;
    private Integer pack;
    private String packUnit;
    private String drugManf;
    private String admission;
    private String frequency;
    private String dosage;
    private String drunit;
    private String dosageTotal;
    private Integer useDays;
    private String remark;
    private String licenseNumber;
    private BigDecimal price;
    private BigDecimal totalPrice;

    private String otcFlag ;

    private String doseUnit ;
}
