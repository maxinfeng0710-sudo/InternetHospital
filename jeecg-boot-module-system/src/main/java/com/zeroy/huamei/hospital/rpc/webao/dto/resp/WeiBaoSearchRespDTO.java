package com.zeroy.huamei.hospital.rpc.webao.dto.resp;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WeiBaoSearchRespDTO {

    // id
    private Long id;

    // 商品编码
    private String productCode;

    // 名称
    private String name;

    // 通用名
    private String commonName;

    // 品牌名
    private String brandName;

    // 批准文号
    private String approveNumber;

    // otc标识 0 单轨处方 1 OTC甲类 2 OTC乙类 3 双轨处方 99 其他
    private Integer otcMark;

    // 是否需要处方 值为1，不可直接购买，需要处方单才行；其他情况值可直接购买
    private Integer otcCanBuyFlag;

    // 头图  多张逗号分隔
    private String listIcon;

    // 国标码
    private String countryCode;

    // 商品规格
    private String specs;

    // 厂家
    private String factory;

    // 商品价格
    private BigDecimal showPrice;

    // 商户id
    private Long merchantId;

    // 库存
    private BigDecimal stock;
}
