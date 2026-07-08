package com.zeroy.huamei.hospital.thirdParty.weibao.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeroy.huamei.hospital.api.weiBao.dto.DeliveryTraceDTO;
import lombok.Data;

import java.util.Date;

/**
 * 微保物流轨迹
 *
 * @author lty
 */
@Data
@TableName("weibao_express_detail")
public class WeibaoExpressDetail {

    @TableId(type = IdType.AUTO)
    private Integer id;
    /**
     * 快递id
     */
    private String orderNo;
    /**
     * 物流运单号
     */
    private String deliveryExpressNbr;
    /**
     * 节点描述，长度1-100
     */
    private String operationRemark;
    /**
     * 操作时间
     */
    private Date operationTime;
    /**
     * 状态枚举 10-已发货；20-已完成
     */
    private Integer state;

    public WeibaoExpressDetail(){}

    public WeibaoExpressDetail(DeliveryTraceDTO dto){
        this.deliveryExpressNbr = dto.getDeliveryExpressNbr();
        this.operationRemark = dto.getOperationRemark();
        this.operationTime = dto.getOperationTime();
        this.state = dto.getState();
        this.orderNo = dto.getOrderNo();
    }

}
