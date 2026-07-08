package com.zeroy.huamei.hospital.rpc.zhongJianKeGong.dto;

import lombok.Data;

@Data
public class ConsumeNotifyDTO {
    private String orderId;
    private String uid;
    private String serviceOrderId;
    private String consumeTime;
    private String description;
}
