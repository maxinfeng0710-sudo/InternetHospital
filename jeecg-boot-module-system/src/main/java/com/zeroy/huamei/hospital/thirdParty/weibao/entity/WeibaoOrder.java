package com.zeroy.huamei.hospital.thirdParty.weibao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 微保订单
 *
 * @author lty
 */
@Data
@TableName("weibao_order")
public class WeibaoOrder {

    @TableId(type = IdType.AUTO)
    private Integer id;

    // 华美订单ID
    private Long huameiOrderId;

    // 微保订单编号
    private String orderNo;

    // 是否有效
    private Boolean isEnabled;

    private Date createTime;

    private Integer type;

    public static final int TYPE_PRESCRIPTION = 1;
    public static final int TYPE_SHOP = 2;

    public WeibaoOrder(){}

    public WeibaoOrder(Long huameiOrderId, String orderNo, int type){
        this.huameiOrderId = huameiOrderId;
        this.orderNo = orderNo;
        this.isEnabled = true;
        this.createTime = new Date();
        this.type = type;
    }

}
