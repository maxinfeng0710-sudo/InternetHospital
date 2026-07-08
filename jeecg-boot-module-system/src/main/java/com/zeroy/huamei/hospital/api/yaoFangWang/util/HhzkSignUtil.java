package com.zeroy.huamei.hospital.api.yaoFangWang.util;

import lombok.extern.slf4j.Slf4j;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 浩瀚众康签名工具类（严格遵循文档规则）
 */
@Slf4j
public class HhzkSignUtil {

    // 固定版本号（文档要求默认v1.0）
    private static final String DEFAULT_VERSION = "v1.0";
    // 固定公司名称（文档要求传"hhzk"）
    private static final String DEFAULT_COMPANY = "hhzk";

    /**
     * 获取10位时间戳（秒级，文档要求）
     */
    public static String get10BitTimestamp() {
        return String.valueOf(System.currentTimeMillis() / 1000);
    }

    /**
     * 生成签名（严格按文档规则拼接）
     * @param apiKey 对接key
     * @param timestamp 10位时间戳
     * @param data 请求数据JSON字符串
     * @param apiSecret 对接私钥
     * @return 32位小写MD5签名
     */
    public static String generateSign(String apiKey, String timestamp, String data, String apiSecret) {

        // 1. 按文档要求用LinkedHashMap保证拼接顺序（key-value无间隔）
        Map<String, String> signMap = new LinkedHashMap<>();
        signMap.put("apikey", apiKey);
        signMap.put("timestamp", timestamp);
        signMap.put("version", DEFAULT_VERSION);
        signMap.put("company", DEFAULT_COMPANY);
        signMap.put("data", data);

        // 2. 拼接key+value（无间隔）
        StringBuilder signStr = new StringBuilder();
        for (Map.Entry<String, String> entry : signMap.entrySet()) {
            signStr.append(entry.getKey()).append(entry.getValue());
        }
        // 3. 最后拼接对接私钥
        signStr.append(apiSecret);
        String finalSignStr = signStr.toString();
        log.info("【签名原始字符串】{}", finalSignStr);
        return hashBytes(finalSignStr.getBytes(StandardCharsets.UTF_8));

    }

    public static String hashBytes(byte[] bts) {
        if (bts == null || bts.length == 0)
            return null;
        String s = null;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(bts);
            s = Hex.toString(md.digest());

        } catch (Exception e) {
            e.printStackTrace();
        }
        return s;
    }



    /**
     * 构建公共请求头（含文档要求的所有Header参数）
     */
    public static Map<String, String> buildPublicHeader(String apiKey, String timestamp, String sign) {
        Map<String, String> headerMap = new LinkedHashMap<>();
        headerMap.put("apikey", apiKey);
        headerMap.put("version", DEFAULT_VERSION);
        headerMap.put("timestamp", timestamp);
        headerMap.put("sign", sign);
        headerMap.put("company", DEFAULT_COMPANY);
        return headerMap;
    }
}