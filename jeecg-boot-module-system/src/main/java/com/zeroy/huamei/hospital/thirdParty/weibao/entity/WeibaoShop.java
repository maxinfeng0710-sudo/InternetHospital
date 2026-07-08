package com.zeroy.huamei.hospital.thirdParty.weibao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.rpc.webao.dto.resp.WeiBaoShopRespDTO;
import lombok.Data;

import java.util.Date;

/**
 * 微保商户
 *
 * @author lty
 */
@Data
@TableName("weibao_shop")
public class WeibaoShop {

    @TableId(type = IdType.AUTO)
    private Integer id;

    // 商户id
    private Long merchantId;

    // 商户名
    private String merchantName;

    // 门店id
    private Long shopId;

    // 门店类型：1-同城；2-快递
    private Integer shopType;

    // 经度
    private String lng;

    // 纬度
    private String lat;

    private Date createTime;

    // 0叮当，1京东，默认叮当
    private Integer thirdOpenType;

    public static final int SHOP_TYPE_B2C = 2;
    public static final int SHOP_TYPE_O2O = 1;

    public WeibaoShop(){}

    public WeibaoShop(WeiBaoShopRespDTO dto){
        this.merchantId = dto.getMerchantId();
        this.merchantName = dto.getName();
        this.shopId = dto.getShopId();
        this.shopType = dto.getShopType();
        this.lng = dto.getLongitude();
        this.lat = dto.getLatitude();
        this.createTime = new Date();
        this.thirdOpenType = dto.getThirdOpenType();
    }
}
