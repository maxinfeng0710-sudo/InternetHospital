package com.zeroy.huamei.hospital.api.yaoFangWang.result;

import lombok.Data;
import java.util.List;

/**
 * 物流轨迹查询接口出参结果体
 */
@Data
public class GetLogisticTrackResult {
    /**
     * 物流单号
     */
    private String shipping_code;
    /**
     * 物流公司名称
     */
    private String shipping_send;
    /**
     * 订单编号
     */
    private String order_no;
    /**
     * 物流轨迹列表
     */
    private List<TraceDataDTO> trace_data;

    @Data
    public static class TraceDataDTO {
        /**
         * 操作描述
         */
        private String description;
        /**
         * 操作时间
         */
        private String operate_time;
        /**
         * 操作类型
         */
        private String type;
    }
}
