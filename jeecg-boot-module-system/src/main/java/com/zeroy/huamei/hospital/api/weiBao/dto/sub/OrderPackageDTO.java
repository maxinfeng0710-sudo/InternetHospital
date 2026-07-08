package com.zeroy.huamei.hospital.api.weiBao.dto.sub;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class OrderPackageDTO {

    // 物流公司名称
    private String deliveryCompanyName;

    // 物流单号
    private String deliveryExpressNbr;

    // 出库时间
    private Date orderLogisticsTime;

    // 快递信息
    private List<OrderPackageDetailDTO> orderPackageDetailList;

}
