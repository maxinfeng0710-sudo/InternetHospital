package com.zeroy.huamei.hospital.api.weiBao.dto.sub;

import lombok.Data;

@Data
public class OrderPackageDetailDTO {

    // 商户id
    private String merchantId;

    // 商户名
    private String merchantName;

    // 商品编码
    private String productCode;

    // 商品数量
    private Integer count;
}
