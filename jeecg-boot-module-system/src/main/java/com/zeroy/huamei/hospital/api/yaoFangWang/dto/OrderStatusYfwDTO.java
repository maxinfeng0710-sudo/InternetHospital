package com.zeroy.huamei.hospital.api.yaoFangWang.dto;

import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import lombok.Data;

import java.util.Date;

//订单状态推送
@Data
public class OrderStatusYfwDTO extends BaseDTO {

    //合作方订单号
    private String outOrderNo;

    //药房网订单号
    private String orderNo;

    //支付状态：已支付=1 已退费=2 已发出=3 已送达=4 未发出 =5 已退回=6
    private Integer status;

    //状态时间
    private Date statusTime;

    //描述
    private String remark ;

    //发票地址
    private String invoiceUrl;

}
