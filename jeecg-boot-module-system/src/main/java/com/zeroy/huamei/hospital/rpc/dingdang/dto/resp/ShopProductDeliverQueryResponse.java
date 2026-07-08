package com.zeroy.huamei.hospital.rpc.dingdang.dto.resp;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 运费查询接口响应结果
 */
@Data
public class ShopProductDeliverQueryResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 订单最小起送金额
     */
    private BigDecimal minOrderPrice;

    /**
     * 运费
     */
    private BigDecimal deliverPrice;

    /**
     * 订单免运费金额
     */
    private BigDecimal freePrice;

}
