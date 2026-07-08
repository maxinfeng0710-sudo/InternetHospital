package com.zeroy.huamei.shop.vo;

import com.zeroy.huamei.shop.entity.OrderGoods;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ShopGoodsVO {
    // 商品名
    private String goodsName;

    // 商品划线价
    private BigDecimal originalPrice;

    // 商品单价
    private BigDecimal goodsPrice;

    // 商品数量
    private Integer goodsCount;

    // 商品总价
    private BigDecimal totalPrice;

    // 规格
    private String spec;

    // 生产厂商
    private String productArea;

    //剂型
    private String medicalPotionType;

    //批准文号
    private String approvalnumber;

    //商品名
    private String chineseName;

    public ShopGoodsVO(){}

    public ShopGoodsVO(OrderGoods orderGoods){
        this.goodsName = orderGoods.getGoodsName();
        this.originalPrice = orderGoods.getOriginalPrice();
        this.goodsPrice = orderGoods.getGoodsPrice();
        this.goodsCount = orderGoods.getGoodsCount();
        this.totalPrice = orderGoods.getTotalPrice();
    }

}
