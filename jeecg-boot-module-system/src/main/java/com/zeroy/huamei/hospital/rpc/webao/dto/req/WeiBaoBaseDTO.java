package com.zeroy.huamei.hospital.rpc.webao.dto.req;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class WeiBaoBaseDTO {
    private String appKey;
    private String sign;
    private Long timestamp;
    private String data;

    public WeiBaoBaseDTO(){}

    public WeiBaoBaseDTO(String appKey){
        this.appKey = appKey;
        this.timestamp = System.currentTimeMillis();
    }

    @Override
    public String toString(){
        return JSONObject.toJSONString(this);
    }

}
