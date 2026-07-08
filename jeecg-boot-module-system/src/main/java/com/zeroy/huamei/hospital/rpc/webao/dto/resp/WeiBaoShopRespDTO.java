package com.zeroy.huamei.hospital.rpc.webao.dto.resp;

import lombok.Data;

@Data
public class WeiBaoShopRespDTO {

    // 门店id
    private Long shopId;

    // 名称
    private String name;

    // 经度
    private String longitude;

    // 纬度
    private String latitude;

    // 门店类型  2-b2c；1-o2o；
    private Integer shopType;

    // 配送时效性
    private String deliveryTime;

    // 商户id
    private Long merchantId;

    // 0叮当，1京东，默认叮当
    private Integer thirdOpenType;

    //资质文件
    private String qualification;
}
