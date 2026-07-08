package com.zeroy.huamei.hospital.rpc.webao.util;

import lombok.extern.slf4j.Slf4j;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@Slf4j
public class SignUtil {

    private static final String HMAC_ALGORITHM = "HmacSHA256";

    /**
     * 将参数添加到TreeMap自动排序按k=v&k=v格式拼接
     */
    public static String getParamsString(TreeMap<String, Object> stringTreeMap) {
        StringBuilder result = new StringBuilder();
        Set<Map.Entry<String, Object>> entries = stringTreeMap.entrySet();
        for (Map.Entry<String, Object> entry : entries) {
            Object value = entry.getValue();
            String key = entry.getKey();
            if (value != null) {
                if (result.length() > 0) {
                    result.append("&");
                }
                result.append(key).append("=").append(value);
            }
        }
        return result.toString();
    }
    /**
     * 签名
     */
    public static String sign(String data, String appSecret) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        SecretKeySpec secretKeySpec = new SecretKeySpec(appSecret.getBytes(), HMAC_ALGORITHM);
        mac.init(secretKeySpec);
        byte[] signatureBytes = mac.doFinal(data.getBytes());
        return Base64.getEncoder().encodeToString(signatureBytes);
    }

}
