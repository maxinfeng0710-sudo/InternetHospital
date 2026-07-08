package com.zeroy.huamei.hospital.thirdParty.dingdang.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.rpc.dingdang.dto.resp.ShopLocationQueryResponse;
import lombok.Data;

/**
 * 叮当商户
 *
 * @author qyw
 */
@Data
@TableName("dingdang_shop")
public class DingDangShop {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Long shopId;

    private String name;

    private String longitude;

    private String latitude;

    //1为o2o2为b2c
    private String shopType;

    //资质文件
    private String qualification;

    public DingDangShop(){}


    public DingDangShop(ShopLocationQueryResponse.ShopInfo dto){
        this.name = dto.getName();
        this.shopId = dto.getShopId();
        this.shopType = dto.getShopType();
        this.longitude = dto.getLongitude();
        this.latitude = dto.getLatitude();
        this.qualification = dto.getQualification();
    }
}
