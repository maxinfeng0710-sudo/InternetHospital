package com.zeroy.huamei.hospital.rpc.dingdang.dto.resp;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 根据经纬度查询店铺响应结果
 */
@Data
public class ShopLocationQueryResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 店铺信息
     */
    private ShopInfo shop;

    /**
     * 店铺ID
     */
    private Long b2cShopId;

    /**
     * 店铺信息列表
     */
    private List<ShopInfo> shopInfoList;


    /**
     * 配送时效 请求参数cityName存在时该字段有值
     */
    private String typeText;
    /**
     * 店铺详情
     */
    @Data
    public static class ShopInfo implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long shopId;
        private String name;
        private String longitude;
        private String latitude;
        private String shopType;
        //资质文件
        private String qualification;

        List<String> zizhiImgUrls;
    }
}
