package com.zeroy.huamei.hospital.rpc.webao.dto.resp;

import lombok.Data;

import java.util.List;

@Data
public class WeiBaoConfirmRespDTO {

    // 订单编号
    private String orderNo;

    // 数组对象
    private List<String> childOrderNos;
}
