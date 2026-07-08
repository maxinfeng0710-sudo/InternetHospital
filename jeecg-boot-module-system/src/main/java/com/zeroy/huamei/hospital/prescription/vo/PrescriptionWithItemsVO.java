package com.zeroy.huamei.hospital.prescription.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author lty
 */
@Data
public abstract class PrescriptionWithItemsVO {
    // 来源
    private Integer source;
    // 配送方式：1.同城配送；2.物流配送
    private Integer deliveryType;
    private String pdfPath;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    private BigDecimal totalPrice;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long shopId;
    @JsonSerialize(using = ToStringSerializer.class)
    private Long merchantId;
    // 处方类型：1-西药；3-草药
    private Integer recipeType;


}
