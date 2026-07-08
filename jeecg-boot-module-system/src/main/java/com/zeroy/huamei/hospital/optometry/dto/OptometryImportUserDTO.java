package com.zeroy.huamei.hospital.optometry.dto;

import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.common.DESUtil;
import lombok.Data;

/**
 * @author MXF
 * @date 2023/12/28
 */
@Data
public class OptometryImportUserDTO {
    /**
     * 时间戳
     */
    private Long timestamp;
    /**
     * 时间戳签名
     */
    private String sign;

    private Integer cardTypeId;

    public OptometryImportUserDTO(){
        this.timestamp = System.currentTimeMillis();
        this.sign = DESUtil.encrypt(this.timestamp.toString());
    }

    public String toJSONString() {
        return JSONObject.toJSONString(this);
    }
}
