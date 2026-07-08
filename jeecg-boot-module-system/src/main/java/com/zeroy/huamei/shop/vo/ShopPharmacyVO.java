package com.zeroy.huamei.shop.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.pharmacy.entity.Pharmacy;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopLocationQueryResponse;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoShopRespDTO;
import com.zeroy.huamei.hospital.thirdParty.yifeng.entity.YfShop;
import lombok.Data;

import java.util.List;

@Data
public class ShopPharmacyVO {
    // 商店id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long shopId;
    // 微保商户id
    @JsonSerialize(using = ToStringSerializer.class)
    private Long merchantId;
    // 门店类型  1-o2o 同城；2-b2c 快递；
    private Integer shopType;
    // 店铺名
    private String shopName;

    // 渠道类型 (店铺区分)
    private String channelType;

    //资质文件
    private String qualification;

    //资质文件
    private List<String> qualifications;

    public ShopPharmacyVO(Pharmacy pharmacy, int shopType){
        this.shopId = pharmacy.getId();
        this.shopType = shopType;
        this.shopName = pharmacy.getName();
        this.qualification = pharmacy.getQualification();
        if(12 == pharmacy.getSource()){
            this.channelType = "QBS";
        } else if(18 == pharmacy.getSource()){
            this.channelType = "WB";
        } else if(24 == pharmacy.getSource()){
            this.channelType = "YFW";
        }
    }

    public ShopPharmacyVO(WeiBaoShopRespDTO weiBaoShop){
        this.shopId = weiBaoShop.getShopId();
        this.merchantId = weiBaoShop.getMerchantId();
        this.shopType = weiBaoShop.getShopType();
        this.shopName = weiBaoShop.getName();
        this.qualification = weiBaoShop.getQualification();
        this.channelType = "WB";
    }

    public ShopPharmacyVO(YfShop yfShop){
        this.shopId = yfShop.getPharmacyId();
        this.merchantId = yfShop.getMerchantId();
        this.shopType = 1;
        this.shopName = yfShop.getMerchantName();
        this.channelType = "YF";
        this.qualification = yfShop.getQualification();
    }


    public ShopPharmacyVO(ShopLocationQueryResponse.ShopInfo dingdang,Long merchantId){
        this.shopId = merchantId;
        this.shopType = Integer.valueOf(dingdang.getShopType());
        this.shopName = dingdang.getName();
        this.qualification = dingdang.getQualification();
        this.channelType = "DINGDANG";
        this.merchantId = dingdang.getShopId();
        this.qualifications = dingdang.getZizhiImgUrls();
    }
}
