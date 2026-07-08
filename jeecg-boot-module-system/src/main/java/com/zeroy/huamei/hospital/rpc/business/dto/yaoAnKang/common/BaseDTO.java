package com.zeroy.huamei.hospital.rpc.business.dto.yaoAnKang.common;

import com.zeroy.huamei.common.DESUtil;
import lombok.Data;

@Data
public abstract class BaseDTO {
    // 时间戳
    private Long timestamp;
    // 时间戳签名
    private String sign;

    public BaseDTO(){
        this.timestamp = System.currentTimeMillis();
        this.sign = DESUtil.encrypt(this.timestamp.toString());
    }
}
