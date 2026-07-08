package com.zeroy.huamei.hospital.api.weiBao.dto;

import com.zeroy.huamei.hospital.api.common.dto.BaseDTO;
import com.zeroy.huamei.hospital.api.weiBao.dto.sub.OrderPackageDTO;
import lombok.Data;

import java.util.List;

@Data
public class DeliverySyncDTO extends BaseDTO {

    // 下单接口返回的订单号
    private String orderNo;

    // 快递包裹数组信息
    private List<OrderPackageDTO> orderPackageList;

}
