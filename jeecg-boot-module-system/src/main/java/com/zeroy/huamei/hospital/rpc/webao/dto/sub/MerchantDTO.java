package com.zeroy.huamei.hospital.rpc.webao.dto.sub;

import com.zeroy.huamei.hospital.codex.entity.CodexWeibao;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MerchantDTO {
    // 商户id
    private Long merchantId;

    // 门店id
    private Long shopId;

    // 商户名
    private String merchantName;

    // 处方图片url 支持格式：jpg，png
    private String diagnosisUrl;

    // 0叮当，1京东，默认叮当
    private Integer thirdOpenType;

    // 商品列表
    private List<ProductDTO> products;

    public MerchantDTO(){}

    public MerchantDTO(CodexWeibao weibao, String diagnosisUrl){
        this.merchantId = weibao.getMerchantId();
        this.merchantName = weibao.getMerchantName();
        this.shopId = weibao.getShopId();
        this.diagnosisUrl = diagnosisUrl;
    }

    public MerchantDTO(CodexWeibao weibao){
        this.merchantId = weibao.getMerchantId();
        this.merchantName = weibao.getMerchantName();
        this.shopId = weibao.getShopId();
    }

    public void addProduct(Integer count, String productCode) {
        if (this.products == null) {
            this.products = new ArrayList<>();
        }
        ProductDTO dto = new ProductDTO(count, productCode);
        this.products.add(dto);
    }
}
