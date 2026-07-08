package com.zeroy.huamei.hospital.thirdParty.weibao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.address.entity.PersonAddress;
import com.zeroy.huamei.hospital.api.weiBao.dto.sub.OrderPackageDTO;
import com.zeroy.huamei.hospital.order.entity.HuameiOrder;
import com.zeroy.huamei.shop.entity.OrderAddress;
import com.zeroy.huamei.shop.entity.ShopOrder;
import lombok.Data;

import java.util.Date;

/**
 * 微保快递信息
 *
 * @author lty
 */
@Data
@TableName("weibao_express")
public class WeibaoExpress {

    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 订单ID
     */
    private Long huameiOrderId;

    /**
     * 订单编号
     */
    private String orderNo;
    /**
     * 物流公司名称
     */
    private String deliveryCompanyName;
    /**
     * 物流单号
     */
    private String deliveryExpressNbr;
    /**
     * 出库时间
     */
    private Date orderLogisticsTime;
    /**
     * 收件人
     */
    private String receiver;
    /**
     * 收件人手机号（防止地址修改导致源数据丢失
     */
    private String receiverMobile;
    /**
     * 收件人地址
     */
    private String receiverAddress;
    /**
     * 创建时间
     */
    private Date createTime;
    /**
     * 1-处方订单；2-商城订单
     */
    private Integer source;

    // 10-送出；20-完成
    private Integer status;

    public static final int SOURCE_PRESCRIPTION = 1;
    public static final int SOURCE_SHOP = 2;

    public static final int STATE_SEND = 10;
    public static final int STATE_FINISH = 20;

    public WeibaoExpress(){}

    public WeibaoExpress(OrderPackageDTO orderPackage,
                         HuameiOrder order,
                         WeibaoOrder weibaoOrder,
                         PersonAddress address){
        this.huameiOrderId = order.getId();
        this.orderNo = weibaoOrder.getOrderNo();
        this.deliveryCompanyName = orderPackage.getDeliveryCompanyName();
        this.deliveryExpressNbr = orderPackage.getDeliveryExpressNbr();
        this.orderLogisticsTime = orderPackage.getOrderLogisticsTime();
        this.receiver = address.getRecipient();
        this.receiverMobile = address.getPhone();
        this.receiverAddress = address.fullAddress();
        this.source = SOURCE_PRESCRIPTION;
        this.createTime = new Date();
    }

    public WeibaoExpress(OrderPackageDTO orderPackage,
                         ShopOrder order,
                         WeibaoOrder weibaoOrder,
                         OrderAddress address){
        this.huameiOrderId = (long) order.getId();
        this.orderNo = weibaoOrder.getOrderNo();
        this.deliveryCompanyName = orderPackage.getDeliveryCompanyName();
        this.deliveryExpressNbr = orderPackage.getDeliveryExpressNbr();
        this.orderLogisticsTime = orderPackage.getOrderLogisticsTime();
        this.receiver = address.getName();
        this.receiverMobile = address.getPhone();
        this.receiverAddress = address.getAddress();
        this.source = SOURCE_SHOP;
        this.createTime = new Date();
    }


}
