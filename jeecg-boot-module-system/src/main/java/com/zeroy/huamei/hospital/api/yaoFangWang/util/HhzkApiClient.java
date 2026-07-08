package com.zeroy.huamei.hospital.api.yaoFangWang.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.zeroy.huamei.hospital.api.common.aop.annotation.RpcApiLog;
import com.zeroy.huamei.hospital.api.yaoFangWang.dto.AddressInfoDTO;
import com.zeroy.huamei.hospital.api.yaoFangWang.dto.MedicineBaseDTO;
import com.zeroy.huamei.hospital.api.yaoFangWang.req.*;
import com.zeroy.huamei.hospital.api.yaoFangWang.resp.HhzkCommonResponse;
import com.zeroy.huamei.hospital.api.yaoFangWang.result.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 华美&浩瀚众康对接 接口实现类（修复form-data+解析空指针问题）
 */
@Slf4j
@Component
public class HhzkApiClient {

    @Value("${yaofangwang.apiKey}")
    private String apiKey;

    @Value("${yaofangwang.apiSecret}")
    private String apiSecret;

    @Value("${yaofangwang.baseUrl}")
    private String baseUrl;

    private final RestTemplate restTemplate;

    public HhzkApiClient() {
        this.restTemplate = new RestTemplate();
    }


    public static void main(String[] args) {
        VerifyStoreIsSalesReq req = new VerifyStoreIsSalesReq();
        AddressInfoDTO addressInfoDTO = new AddressInfoDTO();
        addressInfoDTO.setArea("110105");
        addressInfoDTO.setCity("北京市");
        addressInfoDTO.setProvince("北京");
        List<MedicineBaseDTO> medicine_list =  new ArrayList<>();
        MedicineBaseDTO medicineBaseDTO = new MedicineBaseDTO();
        medicineBaseDTO.setMedicineid(175123);
        medicineBaseDTO.setPrice(41.1);
        medicineBaseDTO.setQty(1);
        medicine_list.add(medicineBaseDTO);
        req.setAddress_info(addressInfoDTO);
        req.setMedicine_list(medicine_list);
        String timestamp = HhzkSignUtil.get10BitTimestamp();
        String dataJson = req == null ? "{}" : JSON.toJSONString(req);
        String sign = HhzkSignUtil.generateSign("14D2A21D6281C112B064C72CEE74CAC8", timestamp, dataJson, "5A2509C6CE36832D");
        System.out.printf("sign:%s", sign);
    }


    // 通用请求方法（完全对齐Postman form-data格式，修复编码问题）
    public <T, R> HhzkCommonResponse<R> sendPostRequest(String apiName, T req, Class<R> resultClass, boolean isFormData) {
        try {
            String timestamp = HhzkSignUtil.get10BitTimestamp();
            String dataJson = req == null ? "{}" : JSON.toJSONString(req);
            log.info("【浩瀚众康接口】{} 入参data：{}", apiName, dataJson);

            String sign = HhzkSignUtil.generateSign(apiKey, timestamp, dataJson, apiSecret);
            log.info("【浩瀚众康接口】{} 签名sign：{}", apiName, sign);

            Map<String, String> headerMap = HhzkSignUtil.buildPublicHeader(apiKey, timestamp, sign);
            HttpHeaders headers = new HttpHeaders();
            headerMap.forEach(headers::set);

            // ===================== 核心修复：完全对齐Postman的form-data格式 =====================
            if (isFormData) {
                // 1. 必须设置正确的Content-Type，和Postman完全一致
                headers.setContentType(MediaType.MULTIPART_FORM_DATA);
                MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();

                // 2. 关键修复：把dataJson包装成"纯文本"的FormData参数，和Postman完全一致
                // 解决RestTemplate自动编码导致的格式错误
                formData.add("data", new org.springframework.http.HttpEntity<>(
                        dataJson,
                        new org.springframework.http.HttpHeaders() {{
                            setContentType(org.springframework.http.MediaType.TEXT_PLAIN);
                        }}
                ));

                HttpEntity<?> requestEntity = new HttpEntity<>(formData, headers);
                log.info("【浩瀚众康接口】{} form-data格式已对齐Postman", apiName);

                String requestUrl = baseUrl.endsWith("/") ? baseUrl + apiName : baseUrl + "/" + apiName;
                log.info("【浩瀚众康接口】{} 请求地址：{}", apiName, requestUrl);

                ResponseEntity<String> response = restTemplate.exchange(
                        requestUrl, HttpMethod.POST, requestEntity, String.class
                );

                if (response.getBody() == null || response.getBody().isEmpty()) {
                    log.error("【浩瀚众康接口】{} 响应体为空", apiName);
                    HhzkCommonResponse<R> emptyResponse = new HhzkCommonResponse<>();
                    emptyResponse.setCode(-1001);
                    emptyResponse.setMsg("接口响应为空");
                    return emptyResponse;
                }
                log.info("【浩瀚众康接口】{} 响应体：{}", apiName, response.getBody());

                // 解析响应（保持不变）
                HhzkCommonResponse<R> commonResponse = new HhzkCommonResponse<>();
                JSON.parseObject(response.getBody()).forEach((key, value) -> {
                    if ("code".equals(key)) {
                        commonResponse.setCode(Integer.parseInt(value.toString()));
                    } else if ("msg".equals(key)) {
                        commonResponse.setMsg(value == null ? null : value.toString());
                    } else if ("result".equals(key) && resultClass != null) {
                        try {
                            R result = JSON.parseObject(value.toString(), resultClass);
                            commonResponse.setResult(result);
                        } catch (Exception e) {
                            log.warn("【浩瀚众康接口】{} result字段解析异常：{}", apiName, e.getMessage());
                            commonResponse.setResult(null);
                        }
                    }
                });
                return commonResponse;
            }

        } catch (Exception e) {
            log.error("【浩瀚众康接口】{} 请求异常", apiName, e);
            HhzkCommonResponse<R> errorResponse = new HhzkCommonResponse<>();
            errorResponse.setCode(-1000);
            errorResponse.setMsg("系统异常：" + e.getMessage());
            return errorResponse;
        }
        return null;
    }

    // 各接口实现
    @RpcApiLog("药房网获取物流费用")
    public HhzkCommonResponse<GetLogisticsResult> getLogistics(VerifyStoreIsSalesReq req) {
        return sendPostRequest("guest.hhzk.hhzkapi.getLogistics", req, GetLogisticsResult.class, true);
    }

    @RpcApiLog("药房网下单")
    public HhzkCommonResponse<CreateOrderResult> createOrder(CreateOrderReq req) {
        return sendPostRequest("guest.hhzk.hhzkapi.createOrder", req, CreateOrderResult.class,true);
    }

    @RpcApiLog("药房网获取支付链接")
    public HhzkCommonResponse<GetPaymentUrlResult> getPaymentUrl(GetPaymentUrlReq req) {
        return sendPostRequest("guest.hhzk.hhzkapi.getpaymentUrl", req, GetPaymentUrlResult.class,true);
    }

    @RpcApiLog("药房网物流轨迹查询")
    public HhzkCommonResponse<GetLogisticTrackResult> getOrderLogisticTrack(GetLogisticTrackReq req) {
        return sendPostRequest("guest.hhzk.hhzkapi.getOrderLogisticTrack", req, GetLogisticTrackResult.class,true);
    }

    @RpcApiLog("发票申请")
    public HhzkCommonResponse<GetLogisticTrackResult> applyInvoice(ApplyInvoiceReq req) {
        return sendPostRequest("guest.hhzk.hhzkapi.applyInvoice", req, GetLogisticTrackResult.class,true);
    }

}