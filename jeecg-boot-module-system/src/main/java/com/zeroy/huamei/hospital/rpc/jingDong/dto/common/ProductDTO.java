package com.zeroy.huamei.hospital.rpc.jingDong.dto.common;

import com.zeroy.huamei.hospital.rpc.jingDong.util.JDConstant;
import lombok.Data;

@Data
public class ProductDTO {
    private String productCode;

    public ProductDTO(String typeLogistics){
        // 产品类型：特惠送 、产品类型：特快送
        this.productCode = typeLogistics;
    }

}
