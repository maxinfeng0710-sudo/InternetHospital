package com.zeroy.huamei.shop.vo;

import com.zeroy.huamei.hospital.express.entity.HuameiExpressDetail;
import com.zeroy.huamei.hospital.express.vo.HuameiExpressDetailVO;
import com.zeroy.huamei.hospital.swkExpressDetail.entity.SwkExpressDetail;
import com.zeroy.huamei.hospital.swkExpressDetail.vo.logisticsInformationVO;
import com.zeroy.huamei.shop.entity.OrderAddress;
import com.zeroy.huamei.shop.entity.OrderGoods;
import com.zeroy.huamei.shop.entity.ShopOrder;
import com.zeroy.huamei.shop.helper.ShopStatusHelper;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
public class ShopOrderDetailVO {

    // 主键id
    private Integer id;
    // 商品价格
    private String goodsAmount;
    // 物流价格
    private String expressAmount;
    // 订单总价
    private String totalAmount;
    // 过期时间
    private Date expireTime;
    // 配送类型：1-物流；2-自取；3-同城
    private Integer deliveryType;
    // 订单状态
    // 1-未支付；2-配货中；3-配送中；8-已完成；9-已取消（支付超时或快递退回）；10-已退款
    private Integer status;

    // 支付时间
    private Date payTime;

    // 原商品总价
    private String originalGoodsAmount;

    // 商品优惠金额
    private String goodsDiscount;

    // 物流优惠金额
    private String expressDiscount;


    // 地址信息
    private OrderAddress address;

    // 快递信息
    private HuameiExpressDetailVO express;

    // 商品信息
    private List<ShopGoodsVO> goods;

    private String pharmacyName;

    /**渠道类别**/
    private String channelType;

    /**退款备注信息**/
    private String refundRemark;

    private logisticsInformationVO logisticsInformation;

    /**
     * o2o 配送员轨迹地址
     */
    private String deliverLocationUrl;

    /**
     * o2o 骑手电话
     */
    private String riderMobile;

    /**
     * 物流公司
     */
    private String logisticsCompany;

    /**
     * 是否支持线上退款（true-支持，false-不支持）
     */
    private Boolean supportOnlineRefund;

    /**
     * 是否支持用户发货前取消订单（true-支持，false-不支持）
     */
    private Boolean supportCancelBeforeDelivery;

    /**
     * 送达时间
     */
    private String deliveryTime;

    public ShopOrderDetailVO(){}

    public ShopOrderDetailVO(ShopOrder order, String pharmacyName){
        this.id = order.getId();
        this.goodsAmount = order.getGoodsAmount().stripTrailingZeros().toPlainString();
        this.originalGoodsAmount = order.getOriginalGoodsAmount().stripTrailingZeros().toPlainString();
        this.goodsDiscount = order.getGoodsDiscount()
                .add(order.getEquityGoodsDiscount())
                .add(order.getInsuranceClaim())
                .stripTrailingZeros().toPlainString();
        this.expressAmount = order.getExpressAmount().stripTrailingZeros().toPlainString();
        this.totalAmount = order.getTotalAmount().stripTrailingZeros().toPlainString();
        this.expireTime = order.getExpireTime();
        this.deliveryType = order.getDeliveryType();
        this.payTime = order.getPayTime();
        this.status = ShopStatusHelper.calcOrderStatus(order.getStatus(), order.getDeliveryStatus());
        this.pharmacyName = pharmacyName;
    }

    public void setGoods(List<OrderGoods> orderGoodsList) {
        this.goods = new ArrayList<>();
        for (OrderGoods goods : orderGoodsList) {
            ShopGoodsVO goodsVO = new ShopGoodsVO(goods);
            this.goods.add(goodsVO);
        }
    }

    public void setExpress(HuameiExpressDetail huameiExpressDetail){
        if (huameiExpressDetail == null) {
            return;
        }
        this.express = new HuameiExpressDetailVO();
        this.express.setWaybillCode(huameiExpressDetail.getWaybillCode());
        this.express.setOperationRemark(huameiExpressDetail.getOperationRemark());
        this.express.setOperationTime(huameiExpressDetail.getOperationTime());
        this.express.setRouteCityName(huameiExpressDetail.getRouteCityName());
        this.express.setRouteProvinceName(huameiExpressDetail.getRouteProvinceName());
    }


    public void setLogisticsInformation(SwkExpressDetail swkExpressDetail){
        if (swkExpressDetail == null) {
            return;
        }
        this.logisticsInformation = new logisticsInformationVO();
        this.logisticsInformation.setCourierCompany(swkExpressDetail.getCourierCompany());
        this.logisticsInformation.setTrackingNumber(swkExpressDetail.getTrackingNumber());
    }
}
