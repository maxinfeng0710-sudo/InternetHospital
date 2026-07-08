package com.zeroy.huamei.hospital.rpc.jiuzt.dto;

import lombok.Data;

/**
 * 商品查询返回对象
 * @author lty
 */
@Data
public class SkuDTO {
    /**
     * 是否加急：true : 是   false:  否。 区分B2C还是O2O
     */
    private Boolean emergency;
    /**
     * 店铺ID
     */
    private String merchantShopId;
    /**
     * 店铺商品ID
     */
    private String merchantShopSkuId;
    /**
     * 标品ID
     */
    private String merchantSkuId;
    /**
     * 商品价格
     */
    private Double price;
    /**
     * 商品库存
     */
    private Integer stock;
    /**
     * 更新时间：13位时间戳
     */
    private Long updateTime;
}
