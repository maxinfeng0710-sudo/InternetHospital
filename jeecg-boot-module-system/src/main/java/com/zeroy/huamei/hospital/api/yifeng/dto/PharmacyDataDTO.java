package com.zeroy.huamei.hospital.api.yifeng.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

//益丰药房数据接口请求
@Data
public class PharmacyDataDTO {


    //益丰-药品ID
    @JsonProperty("skuCode")
    private String code;

    //价格
    @JsonProperty("price")
    private String price;

    //价格
    @JsonProperty("stock")
    private String stock;

}
