package com.zeroy.huamei.hospital.api.yaoFangWang.dto;

import lombok.Data;

/**
 * 下单药品明细子实体
 */
@Data
public class MedicineOrderDTO extends MedicineBaseDTO {
    /**
     * 服用方法(如口服､涂抹等) 处方订单必传
     */
    private String usage_instructions;
    /**
     * 药品用法用量(如:每日三次,每次3片) 处方订单必传
     */
    private String usage;
}