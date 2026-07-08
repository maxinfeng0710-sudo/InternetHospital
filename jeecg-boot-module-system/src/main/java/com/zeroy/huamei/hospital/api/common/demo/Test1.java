package com.zeroy.huamei.hospital.api.common.demo;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.api.common.dto.RequestHeaderDTO;
import com.zeroy.huamei.hospital.api.common.util.OpenApiAES;
import com.zeroy.huamei.hospital.api.common.util.SignUtil;

import java.util.UUID;

/**
 * @author MXF
 * @date 2024/8/5
 */
public class Test1 {

    public static void main(String[] args) throws Exception {
        JSONObject body = new JSONObject();

        JSONArray drugs = new JSONArray();
        JSONObject drug = new JSONObject();
        drug.put("code","1");
        drug.put("type",1);
        drug.put("updateTime",1679281304597L);
        drugs.add(drug);
        body.put("drugs", drugs);

        RequestHeaderDTO header = new RequestHeaderDTO();
        header.setTimestamp(System.currentTimeMillis());
        header.setNonce(UUID.randomUUID().toString());
        header.setAppId("drxk");
        header.setSign(SignUtil.generateSign(header,body));

        JSONObject encodeBody = new JSONObject();
        encodeBody.put("data", OpenApiAES.encode(body.toJSONString()));

        String host = "http://localhost:8080/jeecg-boot";

        String response = HttpRequest
                .post(host + "/openApi/drugSync")
                .headerMap(header.toMap(), true)
                .body(encodeBody.toJSONString())
                .execute().body();
        System.out.println(response);
    }
}
