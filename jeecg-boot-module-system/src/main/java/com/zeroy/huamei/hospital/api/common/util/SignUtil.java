package com.zeroy.huamei.hospital.api.common.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zeroy.huamei.hospital.api.common.dto.RequestHeaderDTO;
import com.zeroy.huamei.hospital.zeroyDoctor.entity.ZeroyDoctor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.Serializable;
import java.lang.reflect.Array;
import java.lang.reflect.Member;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.TreeSet;
import java.util.UUID;

/**
 * 签名算法工具类
 *
 * @author lty
 */
@Slf4j
public class SignUtil {

    private final static String SHA256 = "HmacSHA256";

    public static String generateSign(RequestHeaderDTO requestHeader, JSONObject requestBody) {
        // 1.合并请求头和请求体参数。
        JSONObject allParam = new JSONObject(requestBody);
        JSONObject head = JSONObject.parseObject(JSONObject.toJSONString(requestHeader));
        // sign字段不参与签名
        head.remove("sign");
        allParam.putAll(head);
        log.info("allParam : " + allParam.toJSONString());

        // 2.参数key排序
        TreeSet<String> paramKeys = new TreeSet<>(allParam.keySet());
        log.info("paramKeys : " + paramKeys);

        // 3.拼接签名原文（null值不参与签名）
        StringBuilder source = new StringBuilder();
        for (String paramKey : paramKeys) {
            if (allParam.getString(paramKey) == null) {
                continue;
            }
            source.append(paramKey);
            if (allParam.get(paramKey) instanceof JSONObject) {
                source.append(sortValue(allParam.getJSONObject(paramKey)));
            } else if (isJSON(allParam.getString(paramKey))){
                source.append(sortValue(JSONObject.parseObject(JSONObject.toJSONString(allParam.getString(paramKey)))));
            } else if (allParam.get(paramKey) instanceof Collection) {
                break;
            } else {
                source.append(allParam.getString(paramKey));
            }
        }
        log.info("source : " + source);

        // 4.签名
        try {
            Mac hmacSHA256 = Mac.getInstance(SHA256);
            SecretKeySpec secretKey = new SecretKeySpec(requestHeader.getAppId().getBytes(StandardCharsets.UTF_8), SHA256);
            hmacSHA256.init(secretKey);
            byte[] hash = hmacSHA256.doFinal(source.toString().getBytes(StandardCharsets.UTF_8));
            return Base64.encodeBase64String(hash);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return null;
    }

    private static StringBuilder sortValue(JSONObject value) {
        StringBuilder result = new StringBuilder();
        TreeSet<String> paramKeys = new TreeSet<>(value.keySet());
        for (String key : paramKeys) {
            if (value.get(key) instanceof JSONObject) {
                result.append(key);
                result.append(sortValue(value.getJSONObject(key)));
            } else if (isJSON(value.get(key))){
                result.append(key);
                result.append(sortValue(JSONObject.parseObject(JSONObject.toJSONString(value.get(key)))));
            } else if (value.get(key) instanceof Collection) {
                break;
            } else {
                result.append(key);
                result.append(value.get(key));
            }
        }
        return result;
    }

    private static boolean isJSON(Object str) {
        try {
            JSONObject.parseObject(JSONObject.toJSONString(str));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static void main(String[] args) throws Exception {
        RequestHeaderDTO header = new RequestHeaderDTO();
        header.setTimestamp(1725946668208L);
        header.setNonce("518e6a62-eb97-43f5-a0fa-11d5ca3b5971");
        header.setAppId("GafeqgafAGgqeAGvaWQFGAgageqasd");
        JSONObject user = new JSONObject();
        user.put("'uid'", "'31t131413231'");
        user.put("'firstName'", "'Âí'");
        user.put("'lastName'", "'öÎ·å'");
        user.put("'mobile'", "'18908080723'");
        user.put("'gender'", "'ÄÐ'");
        user.put("'birthDate'", "'2001-07-10'");
        user.put("'relationship'", "'oneself'");

        JSONArray selectedExams = new JSONArray();

        // 示例: OSDI (问卷)
        JSONObject osdi = new JSONObject();
        osdi.put("'type'", "'q'");
        osdi.put("'questionnaireType'", "'osdi'");
        osdi.put("'score'", "'100'");
        selectedExams.add(osdi);

        JSONObject session = new JSONObject();
        session.put("'uid'", "'53123412312'");
        session.put("'pdfReportUrl'", "'51312312132'");
        session.put("'imgReportUrl'", "'14123123132131'");
        session.put("'timestamp'", "'1722844190'");
        session.put("'selectedExams'", selectedExams);

        JSONObject body = new JSONObject();
        body.put("id",123456);


        // 创建 body 数据
//        JSONObject body = new JSONObject();
//        body.put("'patient'", user);
//        body.put("'session'", session);

        System.out.println(SignUtil.generateSign(header, body));
    }
}
