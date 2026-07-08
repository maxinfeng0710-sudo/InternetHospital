package com.zeroy.huamei.hospital.rpc.dingdang.dto.req;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 订单取消接口
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCancelRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 三方订单id（必填，长度最大60）
     */
    private String thirdOrderId;
}
