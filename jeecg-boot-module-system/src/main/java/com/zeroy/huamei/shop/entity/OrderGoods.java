package com.zeroy.huamei.shop.entity;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.codex.entity.*;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Description: 订单商品
 * @Date:   2023-08-08
 */
@Data
@TableName("order_goods")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="order_goods对象", description="订单商品")
public class OrderGoods implements Serializable {
    private static final long serialVersionUID = 1L;

	@TableId(type = IdType.AUTO)
    private Integer id;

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

    // 订单id
    private Integer orderId;

    // 商品所有信息
    private String goodsExtraInfo;

    // 关联的业务表id。
    // 订单 order_source = 1 ,关联 zeroy_codex_base表id
    private String bizId;

    //管理子店铺ID
    private Integer merchantId;

    @TableField(exist = false)
    private CodexBase codexBase;

    public void setCount(Integer count){
        this.goodsCount = count;
        if (this.goodsPrice != null) {
            this.totalPrice = this.goodsPrice.multiply(new BigDecimal(this.goodsCount));
        }
    }

    public OrderGoods(){}

    public OrderGoods(CodexQianbs codexQianbs){
        this.goodsName = codexQianbs.getChineseName();
        this.goodsPrice = codexQianbs.getPrice();
        this.bizId = codexQianbs.getBaseId().toString();
        this.goodsExtraInfo = JSON.toJSONString(codexQianbs);
    }

    public OrderGoods(CodexYaoFangWang codexYaoFangWang){
        this.goodsName = codexYaoFangWang.getChineseName();
        this.goodsPrice = codexYaoFangWang.getPrice();
        this.bizId = codexYaoFangWang.getBaseId().toString();
        this.goodsExtraInfo = JSON.toJSONString(codexYaoFangWang);
    }

    public OrderGoods(CodexWeibaoAggregate codexWeibaoAggregate){
        this.goodsName = codexWeibaoAggregate.getChineseName();
        this.goodsPrice = codexWeibaoAggregate.getPrice();
        this.bizId = codexWeibaoAggregate.getBaseId().toString();
        this.goodsExtraInfo = JSON.toJSONString(codexWeibaoAggregate);
    }

    public OrderGoods(CodexWeibao codexWeibao){
        this.goodsName = codexWeibao.getChineseName();
        this.goodsPrice = codexWeibao.getPrice();
        this.bizId = codexWeibao.getBaseId().toString();
        this.goodsExtraInfo = JSON.toJSONString(codexWeibao);
    }

    public OrderGoods(CodexYf codexYf){
        this.goodsName = codexYf.getChineseName();
        this.goodsPrice = codexYf.getPrice();
        this.bizId = codexYf.getBaseId().toString();
        this.goodsExtraInfo = JSON.toJSONString(codexYf);
        this.merchantId = codexYf.getMerchantId();
    }

    public OrderGoods(CodexShuWeiKang codexShuWeiKang){
        this.goodsName = codexShuWeiKang.getChineseName();
        this.goodsPrice = codexShuWeiKang.getPrice();
        this.bizId = codexShuWeiKang.getBaseId().toString();
        this.goodsExtraInfo = JSON.toJSONString(codexShuWeiKang);
    }

    public OrderGoods(CodexDingDang codexDingDang){
        this.goodsName = codexDingDang.getChineseName();
        this.goodsPrice = codexDingDang.getPrice();
        this.bizId = codexDingDang.getBaseId().toString();
        this.goodsExtraInfo = JSON.toJSONString(codexDingDang);
        this.merchantId = codexDingDang.getMerchantId();
    }

    /**
     * 计算原总价，如果有划线价，则按照划线价计算。如果没有划线价，则按实际价格计算
     * @return
     */
    public BigDecimal calcOriginalPrice() {
        /*if (this.originalPrice == null) {
            return this.totalPrice;
        }
        return this.originalPrice.multiply(new BigDecimal(this.goodsCount));*/
        return this.totalPrice;
    }
}
