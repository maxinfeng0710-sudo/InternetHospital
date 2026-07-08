package com.zeroy.huamei.shop.vo;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.zeroy.huamei.hospital.prescription.vo.LogisticsTrajectoryVO;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.helper.ShopStatusHelper;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.jeecgframework.poi.excel.annotation.Excel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class ShopOrderPageVO {

    // 三方单号
    @Excel(name = "三方订单号", width = 15)
    private String thirdPartyId;

    @Excel(name = "订单号", width = 15)
    private Integer id;

    @Excel(name = "下单时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    // 1-未支付；2-配货中；3-配送中；8-已完成；9-已取消（支付超时或快递退回）；10-已退款
    @Excel(name = "订单状态", width = 20, dicCode = "shop_order_status")
    private Integer orderStatus;

    @JsonIgnore
    private Integer status;


    /**
     * 是否支持线上退款（true-支持，false-不支持）
     */
    private Boolean supportOnlineRefund;

    /**
     * 是否支持用户发货前取消订单（true-支持，false-不支持）
     */
    private Boolean supportCancelBeforeDelivery;

    public void setStatus(Integer status){
        this.status = status;
        this.orderStatus = ShopStatusHelper.calcOrderStatus(this.status, this.deliveryStatus);
    }

    @JsonIgnore
    private Integer deliveryStatus;

    public void setDeliveryStatus(Integer deliveryStatus){
        this.deliveryStatus = deliveryStatus;
        this.orderStatus = ShopStatusHelper.calcOrderStatus(this.status, this.deliveryStatus);
    }


    //物流节点
    List<LogisticsTrajectoryVO> logisticsTrajectory;

    // 交付方式：1-物流；2-自取
    private Integer deliveryType;

    @Excel(name = "快递公司", width = 20)
    private String delivery;

    @Excel(name = "物流单号", width = 20)
    private String deliveryWaybillCode;

    @Excel(name = "收货人", width = 20)
    private String name;

    @Excel(name = "地址", width = 40)
    private String address;

    @Excel(name = "手机号", width = 20)
    private String phone;

    @Excel(name = "商品金额", width = 15)
    private BigDecimal goodsAmount;

    @Excel(name = "物流金额", width = 15)
    private BigDecimal expressAmount;

    // 过期时间
    private Date expireTime;

    // 权益中商品优惠金额
    @JsonSerialize(using = ToStringSerializer.class)
    @Excel(name = "商品优惠金额", width = 20)
    private BigDecimal equityGoodsDiscount;

    // 权益中物流优惠金额
    @JsonSerialize(using = ToStringSerializer.class)
    @Excel(name = "运费优惠金额", width = 20)
    private BigDecimal equityExpressDiscount;

    // 权益中保险赔付金额
    @JsonSerialize(using = ToStringSerializer.class)
    @Excel(name = "保险赔付金额", width = 20)
    private BigDecimal insuranceClaim;

    // 总金额
    @Excel(name = "应付金额", width = 20)
    private BigDecimal totalAmount;

    // 商品信息
    private List<ShopGoodsVO> goods;

    // 来源：99-浩瀚众康；103-暖哇
    @Excel(name = "渠道", width = 20, dicCode = "channel")
    private Integer source;

    // 订单来源：CodexBase.SOURCE_XXX
    @Excel(name = "来源", width = 20, dicCode = "codex_source")
    private Integer pharmacy;

    // 药品来源
    @Excel(name = "分店", width = 20)
    private String shopName;

    private String reimbursementAmount;

    /**是否需要发票 1、需要 2、不需要**/
    @Excel(name = "是否需要发票", width = 20, dicCode = "fp_statue")
    private String fpStatue;

    /**税号**/
    @Excel(name = "税号", width = 20)
    private String fpTaxId;

    /**抬头**/
    @Excel(name = "抬头", width = 20)
    private String fpTitle;

    /**电子邮箱**/
    @Excel(name = "电子邮箱", width = 20)
    private String fpEmail;

    /**抬头类型 1、企业 2、个人**/
    @Excel(name = "抬头类型", width = 20, dicCode = "fp_source")
    private String fpSource;

    // 退款备注
    @Excel(name = "退款原因", width = 15)
    private String refundRemark;

    public BigDecimal getEquityGoodsDiscount() {
        return this.equityGoodsDiscount == null ? BigDecimal.ZERO : this.equityGoodsDiscount;
    }
    public BigDecimal getEquityExpressDiscount() {
        return this.equityExpressDiscount == null ? BigDecimal.ZERO : this.equityExpressDiscount;
    }
    public BigDecimal getInsuranceClaim() {
        return this.insuranceClaim == null ? BigDecimal.ZERO : this.insuranceClaim;
    }

    public void setGoods(List<OrderGoods> orderGoodsList) {
        this.goods = new ArrayList<>();
        for (OrderGoods goods : orderGoodsList) {
            ShopGoodsVO goodsVO = new ShopGoodsVO(goods);
            String goodsExtraInfo = goods.getGoodsExtraInfo();
            if(StringUtils.isNotBlank(goodsExtraInfo)){
                JSONObject jsonObject = JSONObject.parseObject(goodsExtraInfo);
                goodsVO.setSpec(jsonObject.get("spec").toString());
                goodsVO.setProductArea(jsonObject.get("productArea").toString());
                goodsVO.setMedicalPotionType(jsonObject.get("medicalPotionType") != null?jsonObject.get("medicalPotionType").toString():"");
                goodsVO.setApprovalnumber(jsonObject.get("approvalNumber") != null ?jsonObject.get("approvalNumber").toString():"");
                goodsVO.setChineseName(jsonObject.get("generalName") != null?jsonObject.get("generalName").toString():"");
            }
            this.goods.add(goodsVO);
        }
    }

    /**
     * 是否支付过期
     */
    public boolean overtimeUnpaid(){
        return this.status == ShopOrder.STATUS_UNPAID && this.expireTime.getTime() < System.currentTimeMillis();
    }
}
