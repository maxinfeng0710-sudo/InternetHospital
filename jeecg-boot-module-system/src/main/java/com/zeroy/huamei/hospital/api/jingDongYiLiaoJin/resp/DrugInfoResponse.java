package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class DrugInfoResponse {

    //推荐结果
    private List<Drug> result;
    //接口返回信息
    private String message;
    //接口状态码
    //0:服务正常；非零:服务异常
    private int status;

    //推荐药品列表。如果返回的用法
    //用量为多个，则也这个列表中，
    //相同的通用名有多个用法用量
    @Data
    public static class Drug {
        private List<DrugDetail> drugs;

    }

    @Data
    public static class DrugDetail {
        //给药方式
        private String delivery;
        //单次剂量单位
        @JsonProperty("single_unit")
        private String singleUnit;
        //开药总量单位
        @JsonProperty("order_unit")
        private String orderUnit;
        //单次剂量
        @JsonProperty("single_dose")
        private String singleDose;
        //包装规格
        private String size;
        //药品通用名
        private String name;
        //开药总量值
        @JsonProperty("order_quality")
        private int orderQuality;
        //用药频次
        private String frequency;

    }
}

