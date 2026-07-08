package com.zeroy.huamei.hospital.jiuzt.express.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.api.jiuzt.dto.OrderPackageBean;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 九州通快递信息
 *
 * @author lty
 */
@Data
@TableName("jiuzt_express")
public class JiuztExpress {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 物流公司编码
     */
    private String deliveryCompanyId;
    /**
     * 物流公司名称
     */
    private String deliveryCompanyName;
    /**
     * 物流单号
     */
    private String deliveryExpressNbr;
    /**
     * 收件人手机号
     */
    private String goodReceiverMobile;
    /**
     * 出库时间
     */
    private Date orderLogisticsTime;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 订单ID
     */
    private Long orderId;

    @TableField(exist = false)
    private List<JiuztExpressDetail> details;

    public JiuztExpress(){}

    public JiuztExpress(OrderPackageBean orderPackage){
        this.createTime = new Date();
        this.deliveryCompanyId = orderPackage.getDeliveryCompanyId();
        this.deliveryCompanyName = orderPackage.getDeliveryCompanyName();
        this.deliveryExpressNbr = orderPackage.getDeliveryExpressNbr();
        this.goodReceiverMobile = orderPackage.getGoodReceiverMobile();
        this.orderLogisticsTime = orderPackage.getOrderLogisticsTime();
        this.details = orderPackage.getOrderPackageDetailList().stream().map(
                JiuztExpressDetail::new
        ).collect(Collectors.toList());
    }

}
