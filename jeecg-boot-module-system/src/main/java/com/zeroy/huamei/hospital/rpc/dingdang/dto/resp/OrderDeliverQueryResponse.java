package com.zeroy.huamei.hospital.rpc.dingdang.dto.resp;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 查询订单物流信息接口-响应结果
 * 对应接口返回的 data 字段内容
 */
@Data
public class OrderDeliverQueryResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 物流单号（必填）
     */
    private String logisticsNo;

    /**
     * 物流商名称（必填）
     */
    private String deliveryName;

    /**
     * 物流明细列表（必填）
     */
    private List<DeliveryInfo> deliveryInfos;

    /**
     * 物流明细实体
     * 对应 deliveryInfos 列表的单个元素
     */
    @Data
    public static class DeliveryInfo implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 物流时间（必填）
         */
        private String ftime;

        /**
         * 物流信息描述（必填）
         */
        private String context;
    }
}
