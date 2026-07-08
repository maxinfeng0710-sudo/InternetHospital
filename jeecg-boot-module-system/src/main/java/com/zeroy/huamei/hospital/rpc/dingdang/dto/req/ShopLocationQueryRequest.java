package com.zeroy.huamei.hospital.rpc.dingdang.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 根据经纬度查询店铺请求参数
 * 接口cmd: ddky.thirdopen.shop.location
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopLocationQueryRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 经度（必填，百度坐标系）
     */
    private String longitude;

    /**
     * 纬度（必填，百度坐标系）
     */
    private String latitude;

    /**
     * 用户收货地址所在城市（非必填）
     */
    private String cityName;
}
