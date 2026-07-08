package com.zeroy.huamei.hospital.rpc.dingdang.util;


import com.zeroy.huamei.hospital.rpc.dingdang.config.DdkyOpenApiConfig;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.TreeMap;

/**
 * 叮当快药签名工具类
 */
@Component
@RequiredArgsConstructor
public class DdkySignUtils {

    private final DdkyOpenApiConfig ddkyOpenApiConfig;

    /**
     * 生成签名
     * @param params 除sign外的所有请求参数
     * @return 大写MD5签名
     */
    public String generateSign(Map<String, String> params) {
        // 1. 按key升序排序
        TreeMap<String, String> sortedMap = new TreeMap<>(params);
        // 2. 拼接key+value
        StringBuilder signStr = new StringBuilder();
        for (Map.Entry<String, String> entry : sortedMap.entrySet()) {
            signStr.append(entry.getKey()).append(entry.getValue());
        }
        // 3. 拼接appSecret，MD5加密后转大写
        signStr.append(ddkyOpenApiConfig.getAppSecret());
        return DigestUtils.md5Hex(signStr.toString()).toUpperCase();
    }

    /**
     * 获取当前时间戳（符合接口格式要求）
     */
    public String getCurrentTimestamp() {
        SimpleDateFormat sdf = new SimpleDateFormat(ddkyOpenApiConfig.getTimestampPattern());
        return sdf.format(new Date());
    }
}
