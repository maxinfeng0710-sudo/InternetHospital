package com.zeroy.huamei.hospital.api.yaoFangWang.req;

import lombok.Data;

/**
 * 物流轨迹查询接口入参
 * 接口名：guest.hhzk.hhzkapi.getOrderLogisticTrack
 */
@Data
public class GetLogisticTrackReq {
    /**
     * 药房网订单号
     */
    private String orderno;
    /**
     * 第三方用户 ID
     */
    private String userid;
}