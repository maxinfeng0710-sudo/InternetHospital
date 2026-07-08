package com.zeroy.huamei.hospital.api.yaoFangWang.resp;

import com.alibaba.fastjson.JSON;
import lombok.Data;

import java.util.List;

/**
 * 物流轨迹查询接口响应实体
 */
@Data
public class LogisticTrackResponse {
    /**
     * 响应状态码
     */
    private Integer code;
    /**
     * 返回结果集
     */
    private LogisticTrackResult result;
    /**
     * 响应描述
     */
    private String msg;

    /**
     * 结果集内部实体
     */
    @Data
    public static class LogisticTrackResult {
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
         * 物流轨迹数据列表
         */
        private List<TraceData> trace_data;
    }

    /**
     * 物流轨迹子数据实体
     */
    @Data
    public static class TraceData {
        /**
         * 操作描述
         */
        private String description;
        /**
         * 操作时间（格式：yyyy-MM-dd HH:mm:ss）
         */
        private java.util.Date operate_time;
        /**
         * 操作类型（揽收/在途/派件/签收/已出库等）
         */
        private String type;
    }


    public static void main(String[] args) {
        // 接口返回的JSON字符串（示例）
        String jsonStr = "{\"code\":1,\"result\":{\"order_no\":\"C2504211352304804\",\"shipping_send\":\"顺丰快递\",\"shipping_code\":\"SF20250421135421\",\"trace_data\":[{\"operate_time\":\"2024-04-21 08:28:12\",\"description\":\"在官网'单资料&签收图'查看签收人信息。【宜春市】您的快件已签收，签收人：金辰 如有疑问请电联快递员 林春梅(15279896125) ，投诉电话:13257914885\",\"type\":\"签收\"}]},\"msg\":null}";

        // 直接解析为实体类
        LogisticTrackResponse response = JSON.parseObject(jsonStr, LogisticTrackResponse.class);

        // 打印解析结果
        System.out.println("状态码：" + response.getCode());
        System.out.println("订单号：" + response.getResult().getOrder_no());
        System.out.println("第一条轨迹：" + response.getResult().getTrace_data().get(0).getDescription());
    }
}
