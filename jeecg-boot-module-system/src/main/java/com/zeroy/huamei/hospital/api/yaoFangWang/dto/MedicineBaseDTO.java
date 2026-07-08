package com.zeroy.huamei.hospital.api.yaoFangWang.dto;

import lombok.Data;

/**
 * 药品基础信息实体（多个接口通用）
 */
@Data
public class MedicineBaseDTO {
    /**
     * 药房网商品ID
     */
    private Integer medicineid;
    /**
     * 商品需求数量
     */
    private Integer qty;
    /**
     * 商品单价
     */
    private Double price;
}
