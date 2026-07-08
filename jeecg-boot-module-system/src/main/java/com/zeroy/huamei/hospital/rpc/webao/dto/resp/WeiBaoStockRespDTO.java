package com.zeroy.huamei.hospital.rpc.webao.dto.resp;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WeiBaoStockRespDTO {

    // 商品唯一编码
    private String productCode;

    // 库存
    private Integer stock;

    // 单价
    private BigDecimal showPrice;
}
