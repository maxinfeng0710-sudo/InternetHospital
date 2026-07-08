package com.zeroy.huamei.hospital.rpc.dingdang.dto.req;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 查询店铺商品信息接口-业务请求参数
 * 对应接口 paramJson 字段内容
 * 接口cmd: ddky.thirdopen.product.list
 * 备注：name、skuId、categoryId 三者必传其一
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopProductListQueryRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 店铺id（必填）
     */
    private Long shopId;

    /**
     * 搜索关键词：包含症状、商品名、品牌等信息（非必填）
     */
    private String name;

    /**
     * skuId，多个以英文逗号分隔（非必填）
     */
    private String skuId;

    /**
     * 分类ID（非必填）
     */
    private Long categoryId;

    /**
     * 页码，默认1（非必填）
     */
    private Integer pageNo;

    /**
     * 每页条数，最大20条（非必填）
     */
    private Integer pageSize;

    /**
     * 城市名，有处方药查询时必传（非必填）
     */
    private String cityName;
}
