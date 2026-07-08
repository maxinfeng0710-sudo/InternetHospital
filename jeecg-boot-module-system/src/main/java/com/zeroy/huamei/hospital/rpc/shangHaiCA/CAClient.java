package com.zeroy.huamei.hospital.rpc.shangHaiCA;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.common.HttpUtil;
import com.zeroy.huamei.hospital.rpc.jiuzt.service.IRequestLogService;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.MKeyParamDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.ResponseDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.SealSignParamDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.dto.UserRegisterDTO;
import com.zeroy.huamei.hospital.rpc.shangHaiCA.util.CASignature;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@Slf4j
@RequiredArgsConstructor
public class CAClient {

    private final IRequestLogService requestLogService;

    @Value("${shanghai.ca.url}")
    private String path;
    @Value("${shanghai.ca.api-key}")
    private String apiKey;
    @Value("${shanghai.ca.api-secret}")
    private String apiSecret;
    @Value("${shanghai.ca.pdf_sign_seal_strategy_id}")
    private String pdfSignSealStrategyId;

    @Value("${shanghai.ca.server_sign_seal_strategy_id}")
    private String serverSignSealStrategyId;

    @Value("${shanghai.ca.server_sign_seal_used}")
    private String serverSignSealUsed;

    @Value("${shanghai.ca.appId}")
    private String appId;
    @Value("${shanghai.ca.privateKey}")
    private String privateKey;
    @Value("${shanghai.ca.yanQianUrl}")
    private String yanQianUrl;

    private final String M_KEY_URL = "/mkey/PDFSign";
    private final String SEAL_URL = "/seal/serverSign";

    private final String CERT_URL = "/openapi/v1/user/cert";

    private final String EXPIRE_URL = "/openapi/v1/user/expire";

    private final String SEAL_NEW_URL = "/openapi/v1/user/seal";

    private final String SEAL_REGISTER_URL = "/openapi/v1/user/register";

    private final String SEAL_STATUS_URL = "/openapi/v1/user/status";

    private final String SEAL_UPDATE_URL = "/openapi/v1/user/update";

    /**
     * 医生签名
     */
    public ResponseDTO MKeySign(MKeyParamDTO param) {
        param.setApi_key(apiKey);
        param.setApi_secret(apiSecret);
        if (param.getSeal() != null) {
            param.getSeal().setSeal_strategy_id(pdfSignSealStrategyId);
        }
        param.getSeal().setPicture(null);
        JSONObject responseJSON = HttpUtil.post(path + M_KEY_URL, JSONObject.toJSONString(param));
        ResponseDTO response = new ResponseDTO(responseJSON);
        requestLogService.saveCALog(path + M_KEY_URL, param, responseJSON);

        return response;
    }

    /**
     * 盖公章
     */
    public ResponseDTO sealSign(SealSignParamDTO param) {
        param.setApi_key(apiKey);
        param.setApi_secret(apiSecret);
        if (param.getSeal() != null) {
            param.getSeal().setSeal_strategy_id(serverSignSealStrategyId);
        }
        JSONObject responseJSON = HttpUtil.post(path + SEAL_URL, JSONObject.toJSONString(param));
        ResponseDTO response = new ResponseDTO(responseJSON);
        requestLogService.saveCALog(path + SEAL_URL, param, responseJSON);
        return response;
    }

    /**
     * 盖公章-已使用
     */
    public ResponseDTO sealSignShiYong(SealSignParamDTO param) {
        param.setApi_key(apiKey);
        param.setApi_secret(apiSecret);
        if (param.getSeal() != null) {
            param.getSeal().setSeal_strategy_id(serverSignSealUsed);
        }
        JSONObject responseJSON = HttpUtil.post(path + SEAL_URL, JSONObject.toJSONString(param));
        ResponseDTO response = new ResponseDTO(responseJSON);
        requestLogService.saveCALog(path + SEAL_URL, param, responseJSON);
        return response;
    }


    /**
     * 获取用户证书
     */
    public ResponseDTO cert(String mobile) {
        try {
            // 1. 拼接签名字符串
            String signData = "appId=" + appId + "&id=" + mobile;
            // 2. 生成签名（Base64 + URLEncode）
            String sign = CASignature.signature(privateKey, signData.getBytes("UTF-8"));
            String encodedSign = java.net.URLEncoder.encode(sign, "UTF-8");
            // 3. 构造请求参数（JSON格式）
            JSONObject param = new JSONObject();
            param.put("appId", appId);
            param.put("id", mobile);
            param.put("sign", encodedSign);
            // 4. 发起请求
            JSONObject responseJSON = HttpUtil.postForm(yanQianUrl + CERT_URL, param);
            // 5. 日志记录
            requestLogService.saveCALog(yanQianUrl + CERT_URL, param, responseJSON);
            // 6. 返回封装后的响应
            return new ResponseDTO(responseJSON,"cert");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseDTO(null,"cert");
    }

    /**
     * 获取免密时间
     */
    public ResponseDTO expire(String mobile) {
        try {
            // 1. 拼接签名字符串
            String signData = "appId=" + appId + "&id=" + mobile;
            // 2. 生成签名（Base64 + URLEncode）
            String sign = CASignature.signature(privateKey, signData.getBytes("UTF-8"));
            String encodedSign = java.net.URLEncoder.encode(sign, "UTF-8");
            // 3. 构造请求参数（JSON格式）
            JSONObject param = new JSONObject();
            param.put("appId", appId);
            param.put("id", mobile);
            param.put("sign", encodedSign);
            JSONObject responseJSON = HttpUtil.postForm(yanQianUrl + EXPIRE_URL, param);
            ResponseDTO response = new ResponseDTO(responseJSON,"expire");
            requestLogService.saveCALog(yanQianUrl + EXPIRE_URL, param, responseJSON);
            return response;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseDTO(null,"expire");
    }

    /**
     * 获取免密时间
     */
    public ResponseDTO seal(String mobile) {
        try {
            // 1. 拼接签名字符串
            String signData = "appId=" + appId + "&id=" + mobile;
            // 2. 生成签名（Base64 + URLEncode）
            String sign = CASignature.signature(privateKey, signData.getBytes("UTF-8"));
            String encodedSign = java.net.URLEncoder.encode(sign, "UTF-8");
            // 3. 构造请求参数（JSON格式）
            JSONObject param = new JSONObject();
            param.put("appId", appId);
            param.put("id", mobile);
            param.put("sign", encodedSign);
            JSONObject responseJSON = HttpUtil.postForm(yanQianUrl + SEAL_NEW_URL, param);
            ResponseDTO response = new ResponseDTO(responseJSON,"seal");
            requestLogService.saveCALog(yanQianUrl + SEAL_NEW_URL, param, responseJSON);
            return response;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseDTO(null,"expire");
    }

    /**
     * 用户信息注册
     */
    public ResponseDTO register(UserRegisterDTO userRegisterDTO) {
        try {
            // 1. 拼接签名字符串
            String encodedUserName = URLEncoder.encode(userRegisterDTO.getUserName(), StandardCharsets.UTF_8.toString());
            String signData = "appId=" + appId + "&id=" + userRegisterDTO.getTelephone();
            // 2. 生成签名（Base64 + URLEncode）
            log.info("请求参数加密:{}",signData);
            String sign = CASignature.signature(privateKey, signData.getBytes("UTF-8"));
            String encodedSign = java.net.URLEncoder.encode(sign, "UTF-8");
            // 3. 构造请求参数（JSON格式）
            JSONObject param = new JSONObject();
            param.put("appId", appId);
            param.put("id", userRegisterDTO.getTelephone());
            param.put("userName", encodedUserName);
            param.put("idNoType", userRegisterDTO.getIdNoType());
            param.put("idNo", userRegisterDTO.getIdNo());
            param.put("telephone", userRegisterDTO.getTelephone());
            param.put("sign", encodedSign);
            log.info("请求URL:{}",yanQianUrl + SEAL_REGISTER_URL);
            log.info("请求参数:{}",JSON.toJSONString(param));
            JSONObject responseJSON = HttpUtil.postForm(yanQianUrl + SEAL_REGISTER_URL, param);
            ResponseDTO response = new ResponseDTO(responseJSON,"seal");
            log.info("返回参数:{}",JSON.toJSONString(response));
            requestLogService.saveCALog(yanQianUrl + SEAL_REGISTER_URL, param, responseJSON);
            return response;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseDTO(null,"CA");
    }

    /**
     * 用户信息更新
     */
    public ResponseDTO registerUpdate(UserRegisterDTO userRegisterDTO) {
        try {
            // 1. 拼接签名字符串
            String encodedUserName = URLEncoder.encode(userRegisterDTO.getUserName(), StandardCharsets.UTF_8.toString());
            String signData = "appId=" + appId + "&id=" + userRegisterDTO.getId();
            // 2. 生成签名（Base64 + URLEncode）
            String sign = CASignature.signature(privateKey, signData.getBytes("UTF-8"));
            String encodedSign = java.net.URLEncoder.encode(sign, "UTF-8");
            // 3. 构造请求参数（JSON格式）
            JSONObject param = new JSONObject();
            param.put("appId", appId);
            param.put("id", userRegisterDTO.getTelephone());
            param.put("userName", encodedUserName);
            param.put("idNoType", userRegisterDTO.getIdNoType());
            param.put("idNo", userRegisterDTO.getIdNo());
            param.put("telephone", userRegisterDTO.getTelephone());
            param.put("sign", encodedSign);
            JSONObject responseJSON = HttpUtil.postForm(yanQianUrl + SEAL_UPDATE_URL, param);
            ResponseDTO response = new ResponseDTO(responseJSON,"seal");
            log.info("返回参数:{}",JSON.toJSONString(response));
            requestLogService.saveCALog(yanQianUrl + SEAL_UPDATE_URL, param, responseJSON);
            return response;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseDTO(null,"CA");
    }

    /**
     * 更新用户状态
     */
    public ResponseDTO registerStatus(UserRegisterDTO userRegisterDTO) {
        try {
            // 1. 拼接签名字符串
            String signData = "appId=" + appId + "&id=" + userRegisterDTO.getId()
                    + "status=" + userRegisterDTO.getStatus();
            // 2. 生成签名（Base64 + URLEncode）
            String sign = CASignature.signature(privateKey, signData.getBytes("UTF-8"));
            String encodedSign = java.net.URLEncoder.encode(sign, "UTF-8");
            // 3. 构造请求参数（JSON格式）
            JSONObject param = new JSONObject();
            param.put("appId", appId);
            param.put("id", userRegisterDTO.getId());
            param.put("sign", encodedSign);
            JSONObject responseJSON = HttpUtil.postForm(yanQianUrl + SEAL_STATUS_URL, param);
            ResponseDTO response = new ResponseDTO(responseJSON,"seal");
            requestLogService.saveCALog(yanQianUrl + SEAL_STATUS_URL, param, responseJSON);
            return response;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ResponseDTO(null,"CA");
    }

    public static void main(String[] args) {
        ResponseDTO responseDTO11 =  new ResponseDTO(null,"cert");
        System.out.printf(JSON.toJSONString(responseDTO11));
        try {
            // 1. 拼接签名字符串
            String signData = "appId=" + "15" + "&id=" + "14100000001";
            // 2. 生成签名（Base64 + URLEncode）
            String privateKey= "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCqYABEKz2PpHwtUf1/PSowSpUVT5Nw6EbX+7H0ClWTN7di4pwrWrduaamTS9e7+hU6PWo95zWyiF7VxvW++Z/bPSHpHRide/YHPmuKcU6NdFcGwDdzsiEudlNJJaIjjeY4yXjMOdoNp86CSBAaMYaT7y8BbUzO+Yj2b1fMNpoRRjaRZuQf3qE3QwBOvQq78yX0upWRf4W3tfPUmT/HLBHsYYGspCfQACpA5PYIxnbNq3cMUI6TtZLHqZ+SA+SExC8IUl92fKChV6gTjy0NLuSRujj4xwWIze3x+KhAiYmivOHyZ0fNUQ/b0MRrmbUM7NA864A7NBm/2Wr50M0TBtdFAgMBAAECggEAXJxiiKuYgwQ+G8R9rzRoQmfIMhVXaABawfym9qjHa4bVwIK9sTNWkkYNT2vikOOXtli773pGzg0iv8Guw2idZGcOj9CpGLHRQo7DljWRJYMf6yOBAPrK3p6jFxfF0t3HTwb1Cs5HoTSeJGNXnWVeafuR6YyoO7mYoZxUdUUY6loEhjLBIQgZio86JX1i/jgrh42lsY89IC4ljbHFZSC+BjEya4vzoEjPKqrmshax1sPcuLqnP4CzwjAytk0TioqjZ4lECIeGaYD4tOA4viCY7bLf3DcjlaFMp4nbp96DyXjjqKVVB0qSg4MX4m6yJbb0NfAatuuXxnyUmwT6TjPB4QKBgQDhmnU4mZtVzjj86D7EvQ9Hw1K7ZwCMCEaaw1NWzP9UOY/TAUaEcKyQUpj9lPQSntxVE5udUhtWIpNfQX9IOTJmisb3AY3cZt2ASaid1cw/55k2DKnVqreDTTLMd0uJf4lq9HjGOSD56IDdpekwCzgg0oYk1L9+PnuSjSMeiZ/k+wKBgQDBVJltwPNdrD0WZTtaNLwhV69jg4LzmHkjLCAeDD1j6GecLmVKSnvKT9dfUo3ksJQ9Es+7i7TjdUjr7lPnYQasejvun7yV/+ZkVyUutCCm+fRNYKbu0BUiqTXTJnlrEViCMPmeSlEhD0TlhnYijaB+HLJjVzulF1MwCohj80EAvwKBgQDNsU9ZSKwZIspQxMueAyZwbsT6uqIECvOc3aQZixTtTQI2B36s+DJN8BEve2TBqXgIVbVXTepAsYuemRAc4JF0bumTgiY+oscn1YDYT3tHdLj7T7Z1ao6hN3yuccI8Xj0DeFy5lpLbaEI+VKv0svX87xWBdTwXNY7jgq1XhXF0iwKBgBeMpY/P9BUR+PL0a9FmIRByrOOTTm07wm29X0Apv4Se95f3stDk18ViClsLJEuaEsSJuRIgR215iONsSX4ivHxf+1Lq1D71R+wrDVVuDZgpVE/kmRD3+csaD3tj8WBQYZaiPpXAebdsM7k9ssAsvkL+XeBp7NMET1bHwatjIyTjAoGBAJIMvOFTXOB35Efj0kc9ugWTuPhvjTiBl1yXHDgbL9kvGTRLI2urFnDf71ytHqk8mIrUX/2y3/RM2/G4DE7AHZq9zr+oexvhzbC5/GCIAbRav+sNUeQuI/ekMUmvavayXxEDKNlsKDbqeKIJHYLtGinNDoUrjDBLwxoG67/1dBfr";
            String sign = CASignature.signature(privateKey, signData.getBytes("UTF-8"));
            String encodedSign = java.net.URLEncoder.encode(sign, "UTF-8");
            // 3. 构造请求参数（JSON格式）
            JSONObject param = new JSONObject();
            param.put("appId", "15");
            param.put("id", "14100000001");
            param.put("sign", encodedSign);
            // 4. 发起请求
            JSONObject responseJSON = HttpUtil.postForm("https://device.cloud.mkeysec.net/openapi/v1/user/cert", param);
            // 6. 返回封装后的响应
            ResponseDTO responseDTO = new ResponseDTO(responseJSON,"cert");
            System.out.printf(JSON.toJSONString(responseDTO));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
