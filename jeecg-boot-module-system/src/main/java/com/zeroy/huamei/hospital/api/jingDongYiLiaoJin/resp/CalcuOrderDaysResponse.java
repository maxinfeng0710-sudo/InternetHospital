package com.zeroy.huamei.hospital.api.jingDongYiLiaoJin.resp;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.util.List;

@Data
public class CalcuOrderDaysResponse {

    private int status;
    private String message;
    private Result result;


    @Data
    public static class Result {
        private List<Drug> drugs;
    }

    @Data
    public static class Drug {
        //药品通用名
        private String name;
        //包装规格
        private String size;
        //开药天数
        @JsonProperty("order_days")
        private int orderDays;
        //开药总量值
        @JsonProperty("order_quality")
        private String orderQuality;
        //开药总量单位 盒
        @JsonProperty("order_unit")
        private String orderUnit;

        //单次剂量单位
        @JsonProperty("single_unit")
        private String singleUnit;

        //单词计量
        @JsonProperty("single_dose")
        private String singleDose;

        //给药方式
        private String delivery;

        //用药频次
        private String frequency;

        //来源
        private String source;
    }
}
