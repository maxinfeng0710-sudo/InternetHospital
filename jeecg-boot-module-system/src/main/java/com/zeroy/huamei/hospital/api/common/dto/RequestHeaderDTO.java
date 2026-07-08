package com.zeroy.huamei.hospital.api.common.dto;

import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@Data
public class RequestHeaderDTO {
    private Long timestamp;
    private String nonce;
    private String sign;
    private String appId;

    public RequestHeaderDTO() {
    }

    public RequestHeaderDTO(HttpServletRequest req) {
        this.appId = req.getHeader("appId");
        this.nonce = req.getHeader("nonce");
        this.sign = req.getHeader("sign");
        String time = req.getHeader("timestamp");
        if (NumberUtil.isNumber(time)) {
            this.timestamp = Long.parseLong(time);
        }
    }

    public Map<String, String> toMap() {
        Map<String, String> map = new HashMap<>();
        map.put("timestamp", this.getTimestamp().toString());
        map.put("nonce", this.getNonce());
        map.put("sign", this.getSign());
        map.put("appId", this.getAppId());
        return map;
    }

    @Override
    public String toString(){
        return JSONObject.toJSONString(this);
    }
}
