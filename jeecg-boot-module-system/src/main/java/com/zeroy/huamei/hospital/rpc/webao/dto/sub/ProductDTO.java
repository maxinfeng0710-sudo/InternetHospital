package com.zeroy.huamei.hospital.rpc.webao.dto.sub;

import lombok.Data;

@Data
public class ProductDTO {
    // 商品编码
    private String productCode;

    // 商品数量
    private Integer count;

    public ProductDTO(){}

    public ProductDTO(Integer count, String productCode){
        this.count = count;
        this.productCode = productCode;
    }
}
