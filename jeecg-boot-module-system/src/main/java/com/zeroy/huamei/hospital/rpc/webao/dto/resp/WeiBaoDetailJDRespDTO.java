package com.zeroy.huamei.hospital.rpc.webao.dto.resp;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class WeiBaoDetailJDRespDTO {
    private Long id;

    // 商品编码
    private String productCode;

    // 名称
    private String name;

    // 名称
    private String commonName;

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

    // 商户名
    private String merchantName;

    // 商户头图
    private String merchantIcon;

    // 库存
    private BigDecimal stock;

    // 商品描述
    private String description;

    // 商品描述
    private List<String> images;

    // 门店id
    private Long shopId;

    // 批准文号
    private String approveNumber;

    // 分类名称
    private String categoryName;

    // otc标识 0 单轨处方 1 OTC甲类 2 OTC乙类 3 双轨处方 99 其他
    private Integer otcMark;

    // 是否需要处方：1需要；其它不需要
    private Integer otcCanBuyFlag;

}
