package com.zeroy.huamei.hospital.rpc.dingdang.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


/**
 * 运费查询接口
 * 接口cmd: ddky.thirdopen.product.deliver
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopProductDeliverQueryRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 店铺id必填
     */
    private Long shopId;

    /**
     * 下单用户所在城市名必填
     */
    private String city;

    /**
     * 商品总价格 单位:分必填
     */
    private Long totalPay;
}
