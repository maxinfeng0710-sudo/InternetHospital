package com.zeroy.huamei.hospital.rpc.dingdang.config;


import cn.hutool.core.lang.TypeReference;
import com.alibaba.fastjson.JSON;
import com.zeroy.huamei.hospital.rpc.dingdang.util.DdkySignUtils;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IRequestLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * 叮当快药开放接口通用请求客户端
 */
@Component
@RequiredArgsConstructor
public class DdkyOpenApiClient {

    private final DdkyOpenApiConfig ddkyOpenApiConfig;
    private final DdkySignUtils ddkySignUtils;
    private final RestTemplate restTemplate;
    private final IRequestLogService requestLogService;


    /**
     * 通用POST表单请求方法
     */
    /**
     * 通用POST表单请求方法
     * 直接返回原始JSON字符串，不做任何转换
     */
    /**
     * 通用POST表单请求
     * 只返回原始 JSON 字符串，不做任何转换！
     */
    public String postRequest(String cmd, Object bizParam) {
        // ================== 新增：创建带超时的 RestTemplate（解决超时） ==================
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(20000); // 连接超时 20秒
        factory.setReadTimeout(60000);    // 读取超时 60秒（足够慢接口返回）
        RestTemplate restTemplate = new RestTemplate(factory);
        // ================================================================================

        // 1. 构建公共参数
        Map<String, String> params = new HashMap<>();
        params.put("appId", ddkyOpenApiConfig.getAppId());
        params.put("cmd", cmd);
        params.put("timestamp", ddkySignUtils.getCurrentTimestamp());
        params.put("v", ddkyOpenApiConfig.getVersion());
        params.put("paramJson", com.alibaba.fastjson.JSON.toJSONString(bizParam));

        // 2. 签名
        String sign = ddkySignUtils.generateSign(params);
        params.put("sign", sign);

        // 3. 请求头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        // 4. 表单参数
        MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
        params.forEach(requestBody::add);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(requestBody, headers);

        // 5. 请求（使用带超时的 restTemplate）
        String resp = restTemplate.postForObject(
                ddkyOpenApiConfig.getGatewayUrl(),
                request,
                String.class
        );

        // 日志
        requestLogService.saveDingDang(ddkyOpenApiConfig.getGatewayUrl() + cmd,
                com.alibaba.fastjson.JSON.toJSONString(bizParam),
                resp, true);
        return resp;
    }
}
