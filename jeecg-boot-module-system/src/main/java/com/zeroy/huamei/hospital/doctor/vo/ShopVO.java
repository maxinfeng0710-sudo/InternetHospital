package com.zeroy.huamei.hospital.doctor.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.codex.entity.CodexBase;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopLocationQueryResponse;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoShopRespDTO;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfShop;
import jodd.util.StringUtil;
import lombok.Data;

/**
 * @author lty
 */
@Data
public class ShopVO {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long merchantId;

    /**
     * 商品通用名
     */
    private String name;
    /**
     * 配送时效
     */
    private String deliveryTime;


    /**
     * 药房类型
     */
    private Integer source;

    public ShopVO(){}

    public ShopVO(WeiBaoShopRespDTO dto){
        this.id = dto.getShopId();
        this.merchantId = dto.getMerchantId();
        this.name = dto.getName();
        if(StringUtil.isBlank(dto.getDeliveryTime())){
            this.deliveryTime = "快递配送";
        } else {
            this.deliveryTime = dto.getDeliveryTime() + "送达";
        }
    }

    public ShopVO(Pharmacy pharmacy) {
        this.id = pharmacy.getId();
        this.name = pharmacy.getName();
        if (pharmacy.getSource() == CodexBase.SOURCE_WEIBAO_AGGREGATE) {
            this.deliveryTime = "45分钟送达";
        } else {
            this.deliveryTime = "";
        }
    }

    public ShopVO(YfShop yfShop) {
        this.id = yfShop.getPharmacyId();
        this.name = yfShop.getMerchantName();
        this.merchantId = yfShop.getMerchantId();
        this.deliveryTime = "当天送达";
        this.source = 19;
    }

    public ShopVO(ShopLocationQueryResponse.ShopInfo shopInfo,
                  Long pharmacyId,
                  String typeText) {
        this.id = pharmacyId;
        this.name = shopInfo.getName();
        this.merchantId = shopInfo.getShopId();
        this.deliveryTime = typeText;
        this.source = 25;
    }
}
