package com.zeroy.huamei.hospital.rpc.nuanWa.dto;

import lombok.Data;

@Data
public abstract class BaseDTO {
    private String appKey;
    private String timestamp;
    private String signValue;

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp + "";
    }
}
