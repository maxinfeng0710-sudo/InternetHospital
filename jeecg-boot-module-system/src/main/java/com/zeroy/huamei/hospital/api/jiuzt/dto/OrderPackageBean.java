package com.zeroy.huamei.hospital.api.jiuzt.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 快递包裹信息
 * @author lty
 */
@Data
public class OrderPackageBean {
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
     * 2022-09-07 11:00:21
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date orderLogisticsTime;
    /**
     * 快递信息
     * 中台为4的时候必填，其他状态非必填
     */
    private List<OrderPackageDetailBean> orderPackageDetailList;
}
